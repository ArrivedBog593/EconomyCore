package com.github.arrivedbog593.economycore.neoforge;

import com.github.arrivedbog593.economycore.EconomyCore;
import com.github.arrivedbog593.economycore.client.EconomyClient;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;

/**
 * The mod's client-only entry point on NeoForge.
 * <p>
 * Gated on {@link Dist#CLIENT}: a dedicated server has no screens on its
 * classpath, so loading this class there would crash before the world opened.
 * <p>
 * Besides wiring {@link EconomyClient}, gives the mod a Config button in the
 * Mods list: NeoForge's own screen, which edits {@code economycore-client.toml}
 * anywhere, and the server's settings too while a single-player world is open.
 */
@Mod(value = EconomyCore.MOD_ID, dist = Dist.CLIENT)
public final class EconomyCoreNeoForgeClient {

    public EconomyCoreNeoForgeClient(IEventBus modEventBus, ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, (mod, parent) -> new ConfigurationScreen(
                mod, parent, (context, key, element) -> !EconomyClient.EDITED_IN_BANK.equals(key) ? element
                : new ConfigurationScreen.ConfigurationSectionScreen.Element(
                        Component.translatable("economycore.configuration.levels"),
                        EconomyClient.editedInBankTooltip(), EconomyClient.editedInBankNote(), false)));

        modEventBus.addListener(RegisterMenuScreensEvent.class,
                event -> EconomyClient.registerScreens(new EconomyClient.Screens() {
                    @Override
                    public <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void register(
                            MenuType<? extends M> type, EconomyClient.ScreenFactory<M, U> screen) {
                        event.register(type, screen::create);
                    }
                }));
        modEventBus.addListener(EntityRenderersEvent.RegisterRenderers.class,
                event -> EconomyClient.registerRenderers(event::registerEntityRenderer));
        modEventBus.addListener(RegisterGuiLayersEvent.class, event -> event.registerAbove(
                VanillaGuiLayers.SCOREBOARD_SIDEBAR,
                ResourceLocation.fromNamespaceAndPath(EconomyCore.MOD_ID, "purse"),
                EconomyClient::renderHud));
        modEventBus.addListener(RegisterClientReloadListenersEvent.class, event -> event.registerReloadListener(
                (ResourceManagerReloadListener) manager -> EconomyClient.onResourcesReloaded()));

        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class,
                event -> EconomyClient.onLoggingOut());
    }
}
