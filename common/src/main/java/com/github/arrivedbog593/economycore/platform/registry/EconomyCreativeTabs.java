package com.github.arrivedbog593.economycore.platform.registry;

import com.github.arrivedbog593.economycore.loader.Loader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

import java.util.function.Supplier;

public final class EconomyCreativeTabs {

    @SuppressWarnings("unused")
    public static final Supplier<CreativeModeTab> MAIN =
            Loader.INSTANCE.register(BuiltInRegistries.CREATIVE_MODE_TAB, "main", () -> Loader.INSTANCE.creativeTab()
                    .title(Component.translatable("itemGroup.economycore"))
                    .icon(() -> new ItemStack(EconomyItems.EXCHANGE.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(EconomyItems.EXCHANGE.get());
                        output.accept(EconomyItems.SHOP.get());
                        output.accept(EconomyItems.ATM.get());
                        output.accept(EconomyItems.EXCHANGE_CLERK_SPAWN_EGG.get());
                        output.accept(EconomyItems.SHOP_CLERK_SPAWN_EGG.get());
                        output.accept(EconomyItems.BANKER_SPAWN_EGG.get());
                        output.accept(EconomyItems.MERCHANT_PASS.get());
                        // Unbound, so it works for operators and nobody else.
                        // Anyone administering without operator rights gets a
                        // bound one from the command instead.
                        output.accept(EconomyItems.ADMIN_KEY.get());
                    })
                    .build());

    private EconomyCreativeTabs() {
    }

    /** Registers it, by loading this class. */
    public static void init() {
    }
}
