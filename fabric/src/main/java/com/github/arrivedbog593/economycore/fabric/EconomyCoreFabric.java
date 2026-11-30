package com.github.arrivedbog593.economycore.fabric;

import com.github.arrivedbog593.economycore.EconomyCore;
import com.github.arrivedbog593.economycore.loader.PayloadRegistrar;
import com.github.arrivedbog593.economycore.platform.EconomyConfig;
import com.github.arrivedbog593.economycore.platform.EconomyLifecycle;
import com.github.arrivedbog593.economycore.platform.registry.EconomyEntities;
import fuzs.forgeconfigapiport.fabric.api.neoforge.v4.NeoForgeConfigRegistry;
import fuzs.forgeconfigapiport.fabric.api.neoforge.v4.NeoForgeModConfigEvents;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.fml.config.ModConfig;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/**
 * The mod on Fabric.
 * <p>
 * Deliberately thin, as its NeoForge twin is: it registers what the common
 * code asks for and turns Fabric API's events into calls to
 * {@link EconomyLifecycle}, which decides what each one does.
 */
public final class EconomyCoreFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        // Written to the registries at once, so before anything reads them.
        EconomyCore.init();

        // NeoForge's config system, as Forge Config API Port gives it to
        // Fabric: the same file, and the same per-world copy in serverconfig/.
        // The client's own settings are registered by the client entry point.
        NeoForgeConfigRegistry.INSTANCE.register(EconomyCore.MOD_ID, ModConfig.Type.SERVER, EconomyConfig.SPEC);
        NeoForgeModConfigEvents.reloading(EconomyCore.MOD_ID).register(config -> {
            if (config.getSpec() == EconomyConfig.SPEC) {
                EconomyLifecycle.onServerConfigReloaded();
            }
        });

        EconomyEntities.attributes(FabricDefaultAttributeRegistry::register);

        // Both directions are declared on both sides; only the server listens here.
        EconomyLifecycle.registerPayloads(new PayloadRegistrar() {
            @Override
            public <T extends CustomPacketPayload> void playToClient(CustomPacketPayload.Type<T> type,
                                                                     StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
                                                                     Handler<T> handler) {
                PayloadTypeRegistry.playS2C().register(type, codec);
            }

            @Override
            public <T extends CustomPacketPayload> void playToServer(CustomPacketPayload.Type<T> type,
                                                                     StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
                                                                     Handler<T> handler) {
                PayloadTypeRegistry.playC2S().register(type, codec);
                ServerPlayNetworking.registerGlobalReceiver(type,
                        (payload, context) -> handler.handle(payload, FabricServices.context(context)));
            }
        });

        ResourceManagerHelper.get(PackType.SERVER_DATA).registerReloadListener(
                new Identified(ResourceLocation.fromNamespaceAndPath(EconomyCore.MOD_ID, "conversions"),
                        EconomyLifecycle.conversionTable()));

        ServerLifecycleEvents.SERVER_STARTING.register(server -> FabricServices.server = server);
        ServerLifecycleEvents.SERVER_STARTED.register(EconomyLifecycle::onServerStarted);
        ServerLifecycleEvents.SERVER_STOPPING.register(EconomyLifecycle::onServerStopping);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> FabricServices.server = null);
        ServerTickEvents.END_SERVER_TICK.register(EconomyLifecycle::onServerTick);
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resources, success) -> {
            if (success) {
                EconomyLifecycle.onDataReloaded(server);
            }
        });
        CommandRegistrationCallback.EVENT.register((dispatcher, registries, environment) ->
                EconomyLifecycle.registerCommands(dispatcher));
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
                EconomyLifecycle.onPlayerLoggedIn(handler.player));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
                EconomyLifecycle.onPlayerLoggedOut(handler.player));
        // After the death is final: a totem has already had its say by then.
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (entity instanceof ServerPlayer player) {
                EconomyLifecycle.onPlayerDeath(player, source);
            }
        });
        // Fabric cannot refuse an entity, only remove it the moment it arrives:
        // a staff key does not lie loose.
        ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> {
            if (!EconomyLifecycle.mayEnterWorld(entity)) {
                entity.discard();
            }
        });
    }

    /** A reload listener under a name, as Fabric API asks for one. */
    private record Identified(ResourceLocation id, PreparableReloadListener listener)
            implements IdentifiableResourceReloadListener {

        @Override
        public ResourceLocation getFabricId() {
            return id;
        }

        @Override
        public @NotNull CompletableFuture<Void> reload(PreparationBarrier barrier, ResourceManager manager,
                                              ProfilerFiller preparationsProfiler, ProfilerFiller reloadProfiler,
                                              Executor backgroundExecutor, Executor gameExecutor) {
            return listener.reload(barrier, manager, preparationsProfiler, reloadProfiler,
                    backgroundExecutor, gameExecutor);
        }

        @Override
        public @NotNull String getName() {
            return listener.getName();
        }
    }
}
