package com.github.arrivedbog593.economycore.fabric;

import com.github.arrivedbog593.economycore.EconomyCore;
import com.github.arrivedbog593.economycore.loader.Loader;
import com.github.arrivedbog593.economycore.loader.PayloadContext;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Registry;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/**
 * {@link Loader} on Fabric: vanilla's registries, written to at once, and
 * Fabric API's network.
 */
public final class FabricServices implements Loader {

    /** Set while a server runs in this process; see {@link EconomyCoreFabric}. */
    static volatile @Nullable MinecraftServer server;

    @Override
    public <R, T extends R> Supplier<T> register(Registry<R> registry, String name, Supplier<T> factory) {
        T value = Registry.register(registry, ResourceLocation.fromNamespaceAndPath(EconomyCore.MOD_ID, name),
                factory.get());
        return () -> value;
    }

    @Override
    public <E extends BlockEntity> BlockEntityType<E> blockEntityType(BlockEntityFactory<E> factory, Block... blocks) {
        // No data fixer type: the mod has no old versions of these to upgrade.
        return BlockEntityType.Builder.of(factory::create, blocks).build(null);
    }

    @Override
    public <T extends AbstractContainerMenu> MenuType<T> menuType(MenuFactory<T> factory) {
        return new MenuType<>(factory::create, FeatureFlags.VANILLA_SET);
    }

    @Override
    public Item spawnEgg(Supplier<? extends EntityType<? extends Mob>> type, int background, int highlight,
                         Item.Properties properties) {
        // Registered at once on Fabric, so the type is already there.
        return new SpawnEggItem(type.get(), background, highlight, properties);
    }

    @Override
    public CreativeModeTab.Builder creativeTab() {
        return FabricItemGroup.builder();
    }

    @Override
    public @Nullable MinecraftServer currentServer() {
        return server;
    }

    @Override
    public void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        ServerPlayNetworking.send(player, payload);
    }

    @Override
    public void sendToServer(CustomPacketPayload payload) {
        // In a class of its own, loaded only when called: a dedicated server
        // has none of the client's classes it names.
        FabricClientNetwork.send(payload);
    }

    /** A payload's sender, on the server. */
    static PayloadContext context(ServerPlayNetworking.Context context) {
        return new PayloadContext() {
            @Override
            public Player player() {
                return context.player();
            }

            @Override
            public void enqueueWork(Runnable task) {
                // Fabric already calls handlers on the server thread, where
                // this runs the task at once.
                context.server().execute(task);
            }
        };
    }
}
