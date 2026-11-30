package com.github.arrivedbog593.economycore.platform.registry;

import com.github.arrivedbog593.economycore.loader.Loader;
import com.github.arrivedbog593.economycore.platform.block.ExchangeBlockEntity;
import com.github.arrivedbog593.economycore.platform.block.ShopBlockEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.function.Supplier;

public final class EconomyBlockEntities {

    public static final Supplier<BlockEntityType<ExchangeBlockEntity>> EXCHANGE =
            Loader.INSTANCE.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, "exchange", () ->
                    Loader.INSTANCE.blockEntityType(ExchangeBlockEntity::new, EconomyBlocks.exchange()));

    public static final Supplier<BlockEntityType<ShopBlockEntity>> SHOP =
            Loader.INSTANCE.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, "shop", () ->
                    Loader.INSTANCE.blockEntityType(ShopBlockEntity::new, EconomyBlocks.shop()));

    private EconomyBlockEntities() {
    }

    /** Registers them, by loading this class. */
    public static void init() {
    }
}
