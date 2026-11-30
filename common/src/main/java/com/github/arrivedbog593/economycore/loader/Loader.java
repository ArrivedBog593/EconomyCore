package com.github.arrivedbog593.economycore.loader;

import com.github.arrivedbog593.economycore.EconomyCore;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.ServiceLoader;
import java.util.function.Supplier;

/**
 * What NeoForge and Fabric each do their own way, for the code they share.
 * <p>
 * Everything in {@code common/} is plain Minecraft. Where the two loaders
 * differ — how a block is registered, how a packet is sent, which server is
 * running — it asks this, and the loader's own module answers. Each module
 * names its implementation in {@code META-INF/services}, where Java's
 * {@link ServiceLoader} finds it.
 * <p>
 * Events go the other way: each loader listens to its own and calls into
 * {@code platform.EconomyLifecycle}, so nothing here needs to know about them.
 */
public interface Loader {

    /** The running loader's. */
    Loader INSTANCE = load();

    /**
     * Registers something under {@code economycore:<name>}.
     * <p>
     * What comes back is only safe to read once registration has run: at
     * once on Fabric, later on NeoForge. So anything that needs another entry
     * — a block's item, a menu's screen — asks for it inside its factory.
     */
    <R, T extends R> Supplier<T> register(Registry<R> registry, String name, Supplier<T> factory);

    /**
     * A block entity type for these blocks. Vanilla's builder takes a factory
     * type that is not public in plain Minecraft, which {@code common/}
     * compiles against; each loader has it open.
     */
    <E extends BlockEntity> BlockEntityType<E> blockEntityType(BlockEntityFactory<E> factory, Block... blocks);

    /** A menu type whose client side is built from the window id and the inventory alone. */
    <T extends AbstractContainerMenu> MenuType<T> menuType(MenuFactory<T> factory);

    /** A spawn egg for a type that may not be registered yet. */
    Item spawnEgg(Supplier<? extends EntityType<? extends Mob>> type, int background, int highlight,
                  Item.Properties properties);

    /** A builder for one of the mod's own creative tabs, placed by the loader. */
    CreativeModeTab.Builder creativeTab();

    /** The server running in this process, or null, as on a client at the title screen. */
    @Nullable MinecraftServer currentServer();

    /** Sends a payload to one player. Server side. */
    void sendToPlayer(ServerPlayer player, CustomPacketPayload payload);

    /** Sends a payload to the server. Client side only. */
    void sendToServer(CustomPacketPayload payload);

    /** Builds a block entity where its block stands. */
    @FunctionalInterface
    interface BlockEntityFactory<E extends BlockEntity> {
        E create(BlockPos pos, BlockState state);
    }

    /** Builds a menu on the client, where it has no anchor to keep it open. */
    @FunctionalInterface
    interface MenuFactory<T extends AbstractContainerMenu> {
        T create(int containerId, Inventory inventory);
    }

    private static Loader load() {
        // This class's loader, not the thread's: the mod's classes may not be
        // visible from the thread that first touches this one.
        Loader loader = ServiceLoader.load(Loader.class, Loader.class.getClassLoader())
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No " + Loader.class.getName()
                        + " found: the jar of the running loader is missing its META-INF/services entry"));
        EconomyCore.LOG.debug("Running on {}", loader.getClass().getName());
        return loader;
    }
}
