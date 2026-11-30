package com.github.arrivedbog593.economycore.platform.registry;

import com.github.arrivedbog593.economycore.loader.Loader;
import com.github.arrivedbog593.economycore.platform.item.AdminKeyItem;
import com.github.arrivedbog593.economycore.platform.item.MerchantPassItem;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;

import java.util.function.Supplier;

public final class EconomyItems {

    public static final Supplier<BlockItem> EXCHANGE = blockItem("exchange", EconomyBlocks.EXCHANGE);

    public static final Supplier<BlockItem> SHOP = blockItem("shop", EconomyBlocks.SHOP);

    public static final Supplier<BlockItem> ATM = blockItem("atm", EconomyBlocks.ATM);

    /**
     * Clerks, put down like any mob. No staff rank asked: an egg in survival
     * only ever comes out of creative, and whoever has creative can already
     * place the blocks they stand in for.
     */
    public static final Supplier<Item> EXCHANGE_CLERK_SPAWN_EGG = item("exchange_clerk_spawn_egg", () ->
            Loader.INSTANCE.spawnEgg(EconomyEntities.EXCHANGE_CLERK, 0xC9A227, 0x2B2B2B, new Item.Properties()));

    public static final Supplier<Item> SHOP_CLERK_SPAWN_EGG = item("shop_clerk_spawn_egg", () ->
            Loader.INSTANCE.spawnEgg(EconomyEntities.SHOP_CLERK, 0x3C8D4F, 0xE8E0C8, new Item.Properties()));

    public static final Supplier<Item> BANKER_SPAWN_EGG = item("banker_spawn_egg", () ->
            Loader.INSTANCE.spawnEgg(EconomyEntities.BANKER, 0x1F4D2B, 0xD4AF37, new Item.Properties()));

    /**
     * A merchant's pass, used up for days of privileges. Rare, so its name
     * stands out in a tooltip; on sale in the shop only once the owner says.
     */
    public static final Supplier<MerchantPassItem> MERCHANT_PASS = item("merchant_pass", () ->
            new MerchantPassItem(new Item.Properties().rarity(Rarity.RARE)));

    /**
     * Opens a casino block's settings instead of using it.
     * <p>
     * Deliberately not craftable. It is issued with a command, bound to the
     * player it is issued to, and useless to anybody else — a recipe would
     * make all of that decoration.
     * <p>
     * Here rather than with the tables because what it proves is a staff
     * rank, and the staff list is the economy's. The tables accept it too:
     * they depend on the economy, so they may.
     */
    public static final Supplier<AdminKeyItem> ADMIN_KEY = item("admin_key", () ->
            new AdminKeyItem(new Item.Properties()));

    private EconomyItems() {
    }

    private static <I extends Item> Supplier<I> item(String name, Supplier<I> factory) {
        return Loader.INSTANCE.register(BuiltInRegistries.ITEM, name, factory);
    }

    private static Supplier<BlockItem> blockItem(String name, Supplier<? extends Block> block) {
        return item(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }

    /** Registers them, by loading this class. */
    public static void init() {
    }
}
