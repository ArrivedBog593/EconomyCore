package com.github.arrivedbog593.economycore.platform;

import com.github.arrivedbog593.economycore.loader.PayloadRegistrar;
import com.github.arrivedbog593.economycore.platform.command.CounterCommands;
import com.github.arrivedbog593.economycore.platform.item.AdminKeyItem;
import com.github.arrivedbog593.economycore.platform.network.EconomyPayloads;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;

/**
 * Everything the economy does when the game says something happened.
 * <p>
 * Each loader listens to its own events and calls these, and nothing else:
 * what runs on a login, a tick or a death, and in which order, is decided
 * once here, so it cannot drift between NeoForge and Fabric.
 */
public final class EconomyLifecycle {

    private EconomyLifecycle() {
    }

    /** Recipes exist now; see {@link EconomyEvents}. */
    public static void onServerStarted(MinecraftServer server) {
        EconomyEvents.onServerStarted(server);
    }

    public static void onServerStopping(MinecraftServer server) {
        EconomyEvents.onServerStopping(server);
    }

    /** After each server tick. */
    public static void onServerTick(MinecraftServer server) {
        PurseSync.onServerTick(server);
        PassWatch.onServerTick(server);
        SavingsInterest.onServerTick(server);
    }

    /** A {@code /reload} finished: not the data sent to a player who joins. */
    public static void onDataReloaded(MinecraftServer server) {
        EconomyEvents.onDataReloaded(server);
    }

    /** The conversion JSON's reader, to be run with the rest of the server's data. */
    public static PreparableReloadListener conversionTable() {
        return EconomyEvents.conversionTable();
    }

    public static void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher) {
        EconomyEvents.registerCommands(dispatcher);
    }

    public static void registerPayloads(PayloadRegistrar registrar) {
        EconomyPayloads.register(registrar);
    }

    /**
     * A player joined. The welcome credits come first, so the purse they are
     * then sent already has them.
     */
    public static void onPlayerLoggedIn(ServerPlayer player) {
        WelcomeBalance.onPlayerLoggedIn(player);
        PurseSync.onPlayerLoggedIn(player);
        PassWatch.onPlayerLoggedIn(player);
    }

    public static void onPlayerLoggedOut(ServerPlayer player) {
        PassWatch.onPlayerLoggedOut(player);
    }

    /**
     * A player died, for good: after any other mod had its chance to save
     * them, as a totem does.
     */
    public static void onPlayerDeath(ServerPlayer player, DamageSource source) {
        DeathLoss.onPlayerDeath(player, source);
    }

    /**
     * Whether an entity about to come into a server's world may: a staff key
     * lying loose may not, and vanishes ({@link AdminKeyItem#mayEnterWorld}).
     */
    public static boolean mayEnterWorld(Entity entity) {
        return AdminKeyItem.mayEnterWorld(entity);
    }

    /** {@link EconomyConfig#SPEC} was reloaded from its file. */
    public static void onServerConfigReloaded() {
        CounterCommands.onConfigReloaded();
    }
}
