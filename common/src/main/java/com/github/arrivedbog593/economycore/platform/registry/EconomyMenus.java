package com.github.arrivedbog593.economycore.platform.registry;

import com.github.arrivedbog593.economycore.loader.Loader;
import com.github.arrivedbog593.economycore.platform.menu.AdminBankMenu;
import com.github.arrivedbog593.economycore.platform.menu.AdminExchangeMenu;
import com.github.arrivedbog593.economycore.platform.menu.AdminShopMenu;
import com.github.arrivedbog593.economycore.platform.menu.BankMenu;
import com.github.arrivedbog593.economycore.platform.menu.ExchangeMenu;
import com.github.arrivedbog593.economycore.platform.menu.ShopMenu;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

import java.util.function.Supplier;

public final class EconomyMenus {

    public static final Supplier<MenuType<ExchangeMenu>> EXCHANGE = menu("exchange", ExchangeMenu::new);

    public static final Supplier<MenuType<ShopMenu>> SHOP = menu("shop", ShopMenu::new);

    public static final Supplier<MenuType<BankMenu>> BANK = menu("bank", BankMenu::new);

    public static final Supplier<MenuType<AdminShopMenu>> ADMIN_SHOP = menu("admin_shop", AdminShopMenu::new);

    public static final Supplier<MenuType<AdminExchangeMenu>> ADMIN_EXCHANGE =
            menu("admin_exchange", AdminExchangeMenu::new);

    public static final Supplier<MenuType<AdminBankMenu>> ADMIN_BANK = menu("admin_bank", AdminBankMenu::new);

    private EconomyMenus() {
    }

    private static <T extends AbstractContainerMenu> Supplier<MenuType<T>> menu(String name,
                                                                                 Loader.MenuFactory<T> factory) {
        return Loader.INSTANCE.register(BuiltInRegistries.MENU, name, () -> Loader.INSTANCE.menuType(factory));
    }

    /** Registers them, by loading this class. */
    public static void init() {
    }
}
