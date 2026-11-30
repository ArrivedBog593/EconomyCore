package com.github.arrivedbog593.economycore.neoforge;

import com.github.arrivedbog593.economycore.EconomyCore;
import com.github.arrivedbog593.economycore.platform.EconomyClientConfig;
import com.github.arrivedbog593.economycore.platform.EconomyConfig;
import com.github.arrivedbog593.economycore.platform.EconomyLifecycle;
import com.github.arrivedbog593.economycore.platform.network.EconomyPayloads;
import com.github.arrivedbog593.economycore.platform.registry.EconomyEntities;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * The mod on NeoForge.
 * <p>
 * Deliberately thin: it registers what the common code asks for and turns
 * NeoForge's events into calls to {@link EconomyLifecycle}, which decides what
 * each one does.
 */
@Mod(EconomyCore.MOD_ID)
public final class EconomyCoreNeoForge {

    public EconomyCoreNeoForge(IEventBus modEventBus, ModContainer container) {
        EconomyCore.init();
        NeoForgeServices.registerAll(modEventBus);

        container.registerConfig(ModConfig.Type.SERVER, EconomyConfig.SPEC);
        container.registerConfig(ModConfig.Type.CLIENT, EconomyClientConfig.SPEC);

        modEventBus.addListener(EntityAttributeCreationEvent.class,
                event -> EconomyEntities.attributes(event::put));
        modEventBus.addListener(RegisterPayloadHandlersEvent.class,
                event -> EconomyLifecycle.registerPayloads(
                        NeoForgeServices.registrar(event.registrar(EconomyPayloads.VERSION))));
        modEventBus.addListener(ModConfigEvent.Reloading.class, event -> {
            if (event.getConfig().getSpec() == EconomyConfig.SPEC) {
                EconomyLifecycle.onServerConfigReloaded();
            }
        });

        IEventBus game = NeoForge.EVENT_BUS;
        game.addListener(AddReloadListenerEvent.class,
                event -> event.addListener(EconomyLifecycle.conversionTable()));
        game.addListener(ServerStartedEvent.class, event -> EconomyLifecycle.onServerStarted(event.getServer()));
        game.addListener(ServerStoppingEvent.class, event -> EconomyLifecycle.onServerStopping(event.getServer()));
        game.addListener(ServerTickEvent.Post.class, event -> EconomyLifecycle.onServerTick(event.getServer()));
        game.addListener(OnDatapackSyncEvent.class, event -> {
            // Also sent to each player who joins, with that player; only the
            // one without a player follows a /reload.
            if (event.getPlayer() == null) {
                EconomyLifecycle.onDataReloaded(event.getPlayerList().getServer());
            }
        });
        game.addListener(RegisterCommandsEvent.class,
                event -> EconomyLifecycle.registerCommands(event.getDispatcher()));
        game.addListener(PlayerEvent.PlayerLoggedInEvent.class, event -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                EconomyLifecycle.onPlayerLoggedIn(player);
            }
        });
        game.addListener(PlayerEvent.PlayerLoggedOutEvent.class, event -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                EconomyLifecycle.onPlayerLoggedOut(player);
            }
        });
        // Last, and never once another mod has cancelled it: a totem, say,
        // means the player did not die.
        game.addListener(EventPriority.LOWEST, LivingDeathEvent.class, event -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                EconomyLifecycle.onPlayerDeath(player, event.getSource());
            }
        });
        // Refused, the entity is never added: a staff key does not lie loose.
        game.addListener(EntityJoinLevelEvent.class, event -> {
            if (!event.getLevel().isClientSide() && !EconomyLifecycle.mayEnterWorld(event.getEntity())) {
                event.setCanceled(true);
            }
        });
    }
}
