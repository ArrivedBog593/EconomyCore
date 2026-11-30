package com.github.arrivedbog593.economycore.client;

import com.github.arrivedbog593.economycore.platform.registry.EconomyEntities;
import com.github.arrivedbog593.economycore.platform.registry.EconomyMenus;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/**
 * The economy's client-only wiring, for each loader's client entry point to
 * call.
 * <p>
 * Never touched on a dedicated server: it has no screens on its classpath,
 * so loading this class there would crash before the world opened.
 * <p>
 * The exchange and the shop really are containers — they move items — so they
 * get menus, and their screens are bound to those menus here. So is the
 * renderer that draws the clerks who stand behind them.
 */
public final class EconomyClient {

    /**
     * Not edited in the Config screen, on both loaders: the bank levels, whose
     * lines are too long for its fields to show, and which the bank's own
     * settings window edits a level at a time, for the world that is open.
     * The screen cannot leave out a whole section, so the levels' place in
     * it says where they are edited instead of standing empty.
     */
    public static final String EDITED_IN_BANK = "levels";

    private EconomyClient() {
    }

    /** Where the bank levels are edited, for the Config screen's label and note alike. */
    public static Component editedInBankTooltip() {
        return Component.translatable("economycore.configuration.levels.in_bank.tooltip");
    }

    /** What stands in the Config screen in place of the bank levels: a greyed-out note. */
    public static AbstractWidget editedInBankNote() {
        Button note = Button.builder(Component.translatable("economycore.configuration.levels.in_bank"),
                        button -> {
                        })
                .tooltip(Tooltip.create(editedInBankTooltip()))
                .width(Button.DEFAULT_WIDTH)
                .build();
        note.active = false;
        return note;
    }

    /** Takes a screen for a menu, the running loader's way. */
    public interface Screens {
        <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void register(
                MenuType<? extends M> type, ScreenFactory<M, U> screen);
    }

    /**
     * Builds a menu's screen. Vanilla's own interface for this is not public
     * outside its package in plain Minecraft, where {@code common/} compiles;
     * each loader opens it up, and adapts this to it.
     */
    @FunctionalInterface
    public interface ScreenFactory<M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> {
        U create(M menu, Inventory inventory, Component title);
    }

    /** Takes a renderer for an entity type, the running loader's way. */
    public interface Renderers {
        <E extends Entity> void register(EntityType<? extends E> type, EntityRendererProvider<E> renderer);
    }

    public static void registerScreens(Screens screens) {
        screens.register(EconomyMenus.EXCHANGE.get(), ExchangeScreen::new);
        screens.register(EconomyMenus.SHOP.get(), ShopScreen::new);
        screens.register(EconomyMenus.BANK.get(), BankScreen::new);
        screens.register(EconomyMenus.ADMIN_SHOP.get(), AdminShopScreen::new);
        screens.register(EconomyMenus.ADMIN_EXCHANGE.get(), AdminExchangeScreen::new);
        screens.register(EconomyMenus.ADMIN_BANK.get(), AdminBankScreen::new);
    }

    public static void registerRenderers(Renderers renderers) {
        renderers.register(EconomyEntities.EXCHANGE_CLERK.get(), ClerkRenderer::new);
        renderers.register(EconomyEntities.SHOP_CLERK.get(), ClerkRenderer::new);
        renderers.register(EconomyEntities.BANKER.get(), ClerkRenderer::new);
    }

    /**
     * The purse at the side of the screen. Each loader draws it above the
     * scoreboard's sidebar, which {@link PurseHud} keeps clear of.
     */
    public static void renderHud(GuiGraphics graphics,
                                 @SuppressWarnings("unused") DeltaTracker deltaTracker) {
        // The shape both loaders give a HUD layer; the purse needs no partial ticks.
        PurseHud.render(graphics);
    }

    /** A change of resource packs may darken or lighten vanilla's windows, which AUTO follows. */
    public static void onResourcesReloaded() {
        Palette.forgetPacks();
    }

    /** Forgets the last server's purse, so it is not shown on the next one before that one says. */
    public static void onLoggingOut() {
        ClientPurse.forget();
    }
}
