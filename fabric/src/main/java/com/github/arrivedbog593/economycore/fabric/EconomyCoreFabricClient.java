package com.github.arrivedbog593.economycore.fabric;

import com.github.arrivedbog593.economycore.EconomyCore;
import com.github.arrivedbog593.economycore.client.EconomyClient;
import com.github.arrivedbog593.economycore.loader.PayloadRegistrar;
import com.github.arrivedbog593.economycore.platform.EconomyClientConfig;
import com.github.arrivedbog593.economycore.platform.EconomyLifecycle;
import fuzs.forgeconfigapiport.fabric.api.neoforge.v4.NeoForgeConfigRegistry;
import fuzs.forgeconfigapiport.fabric.api.neoforge.v4.client.ConfigScreenFactoryRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;

/**
 * The mod's client-only entry point on Fabric: {@link EconomyClient}'s
 * wiring, the client's side of the payloads, and the Config screen, which
 * Mod Menu shows when it is installed.
 */
public final class EconomyCoreFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        // Only where there is a screen to show them on, as on NeoForge.
        NeoForgeConfigRegistry.INSTANCE.register(EconomyCore.MOD_ID, ModConfig.Type.CLIENT, EconomyClientConfig.SPEC);

        // The types were declared by the main entry point; the client listens here.
        EconomyLifecycle.registerPayloads(new PayloadRegistrar() {
            @Override
            public <T extends CustomPacketPayload> void playToClient(CustomPacketPayload.Type<T> type,
                                                                     StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
                                                                     Handler<T> handler) {
                ClientPlayNetworking.registerGlobalReceiver(type,
                        (payload, context) -> handler.handle(payload, FabricClientNetwork.context(context)));
            }

            @Override
            public <T extends CustomPacketPayload> void playToServer(CustomPacketPayload.Type<T> type,
                                                                     StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
                                                                     Handler<T> handler) {
            }
        });

        EconomyClient.registerScreens(new EconomyClient.Screens() {
            @Override
            public <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void register(
                    MenuType<? extends M> type, EconomyClient.ScreenFactory<M, U> screen) {
                MenuScreens.register(type, screen::create);
            }
        });
        EconomyClient.registerRenderers(EntityRendererRegistry::register);

        // Drawn after the rest of the HUD, so above the scoreboard's sidebar.
        HudRenderCallback.EVENT.register(EconomyClient::renderHud);

        ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(
                new SimpleSynchronousResourceReloadListener() {
                    @Override
                    public ResourceLocation getFabricId() {
                        return ResourceLocation.fromNamespaceAndPath(EconomyCore.MOD_ID, "palette");
                    }

                    @Override
                    public void onResourceManagerReload(ResourceManager manager) {
                        EconomyClient.onResourcesReloaded();
                    }
                });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> EconomyClient.onLoggingOut());

        ConfigScreenFactoryRegistry.INSTANCE.register(EconomyCore.MOD_ID, (mod, parent) -> new ConfigurationScreen(
                mod, parent, (context, key, element) -> !EconomyClient.EDITED_IN_BANK.equals(key) ? element
                : new ConfigurationScreen.ConfigurationSectionScreen.Element(
                        Component.translatable("economycore.configuration.levels"),
                        EconomyClient.editedInBankTooltip(), EconomyClient.editedInBankNote(), false)));
    }
}
