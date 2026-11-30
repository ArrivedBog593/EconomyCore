package com.github.arrivedbog593.economycore.platform.registry;

import com.github.arrivedbog593.economycore.loader.Loader;
import com.github.arrivedbog593.economycore.platform.block.AtmBlock;
import com.github.arrivedbog593.economycore.platform.block.ExchangeBlock;
import com.github.arrivedbog593.economycore.platform.block.ShopBlock;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import java.util.function.Function;
import java.util.function.Supplier;

public final class EconomyBlocks {

    /** Exchanges items for credits and back, at the same rate both ways. */
    public static final Supplier<ExchangeBlock> EXCHANGE = block("exchange", ExchangeBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.GOLD)
                    .strength(3.5F, 9.0F)
                    .sound(SoundType.WOOD)
                    // Not a full cube: neighbors must not hide their faces behind it.
                    .noOcclusion()
                    .requiresCorrectToolForDrops());

    /** Sells goods for credits and never buys them back. */
    public static final Supplier<ShopBlock> SHOP = block("shop", ShopBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_CYAN)
                    .strength(3.5F, 9.0F)
                    .sound(SoundType.WOOD)
                    // Not a full cube: neighbors must not hide their faces behind it.
                    .noOcclusion()
                    .requiresCorrectToolForDrops());

    /** A player's own bank, in a cash machine. Metal, so a pickaxe takes it. */
    public static final Supplier<AtmBlock> ATM = block("atm", AtmBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GREEN)
                    .strength(3.5F, 9.0F)
                    .sound(SoundType.METAL)
                    // Not a full cube: neighbors must not hide their faces behind it.
                    .noOcclusion()
                    .requiresCorrectToolForDrops());

    private EconomyBlocks() {
    }

    private static <B extends Block> Supplier<B> block(String name, Function<BlockBehaviour.Properties, B> factory,
                                                       BlockBehaviour.Properties properties) {
        return Loader.INSTANCE.register(BuiltInRegistries.BLOCK, name, () -> factory.apply(properties));
    }

    /** Registers them, by loading this class. */
    public static void init() {
    }

    public static Block exchange() {
        return EXCHANGE.get();
    }

    public static Block shop() {
        return SHOP.get();
    }
}
