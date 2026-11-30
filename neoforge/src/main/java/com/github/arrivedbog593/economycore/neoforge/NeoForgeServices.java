package com.github.arrivedbog593.economycore.neoforge;

import com.github.arrivedbog593.economycore.EconomyCore;
import com.github.arrivedbog593.economycore.loader.Loader;
import com.github.arrivedbog593.economycore.loader.PayloadContext;
import com.github.arrivedbog593.economycore.loader.PayloadRegistrar;
import net.minecraft.core.Registry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/** {@link Loader} on NeoForge: deferred registers, NeoForge's network, its server hooks. */
public final class NeoForgeServices implements Loader {

    /** One per registry, in the order they were first asked for. */
    private static final Map<ResourceKey<? extends Registry<?>>, DeferredRegister<?>> REGISTERS =
            new LinkedHashMap<>();

    /**
     * Puts every register on the mod bus. Called once, after the common code
     * has asked for all its entries: a register added after this would never
     * be registered.
     */
    static void registerAll(IEventBus modEventBus) {
        REGISTERS.values().forEach(register -> register.register(modEventBus));
    }

    @Override
    @SuppressWarnings("unchecked")
    public <R, T extends R> Supplier<T> register(Registry<R> registry, String name, Supplier<T> factory) {
        DeferredRegister<R> register = (DeferredRegister<R>) REGISTERS.computeIfAbsent(registry.key(),
                key -> DeferredRegister.create(registry.key(), EconomyCore.MOD_ID));
        return register.register(name, factory);
    }

    @Override
    @SuppressWarnings("DataFlowIssue") // No data fixer type, as below.
    public <E extends BlockEntity> BlockEntityType<E> blockEntityType(BlockEntityFactory<E> factory, Block... blocks) {
        // The type is never fixed in a datafixer: the mod has no old versions of these to upgrade.
        return BlockEntityType.Builder.of(factory::create, blocks).build(null);
    }

    @Override
    public <T extends AbstractContainerMenu> MenuType<T> menuType(MenuFactory<T> factory) {
        // No extra data is ever sent, so the buffer, when there is one, is left unread.
        return IMenuTypeExtension.create((containerId, inventory, buffer) -> factory.create(containerId, inventory));
    }

    @Override
    public Item spawnEgg(Supplier<? extends EntityType<? extends Mob>> type, int background, int highlight,
                         Item.Properties properties) {
        return new DeferredSpawnEggItem(type, background, highlight, properties);
    }

    @Override
    public CreativeModeTab.Builder creativeTab() {
        return CreativeModeTab.builder();
    }

    @Override
    public @Nullable MinecraftServer currentServer() {
        return ServerLifecycleHooks.getCurrentServer();
    }

    @Override
    public void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        PacketDistributor.sendToPlayer(player, payload);
    }

    @Override
    public void sendToServer(CustomPacketPayload payload) {
        PacketDistributor.sendToServer(payload);
    }

    /** The common payloads, onto NeoForge's registrar. */
    static PayloadRegistrar registrar(net.neoforged.neoforge.network.registration.PayloadRegistrar registrar) {
        return new PayloadRegistrar() {
            @Override
            public <T extends CustomPacketPayload> void playToClient(CustomPacketPayload.Type<T> type,
                                                                     StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
                                                                     Handler<T> handler) {
                registrar.playToClient(type, codec, (payload, context) -> handler.handle(payload, wrap(context)));
            }

            @Override
            public <T extends CustomPacketPayload> void playToServer(CustomPacketPayload.Type<T> type,
                                                                     StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
                                                                     Handler<T> handler) {
                registrar.playToServer(type, codec, (payload, context) -> handler.handle(payload, wrap(context)));
            }
        };
    }

    private static PayloadContext wrap(IPayloadContext context) {
        return new PayloadContext() {
            @Override
            public Player player() {
                return context.player();
            }

            @Override
            public void enqueueWork(Runnable task) {
                context.enqueueWork(task);
            }
        };
    }
}
