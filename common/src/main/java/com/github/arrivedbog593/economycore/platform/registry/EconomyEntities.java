package com.github.arrivedbog593.economycore.platform.registry;

import com.github.arrivedbog593.economycore.loader.Loader;
import com.github.arrivedbog593.economycore.platform.entity.Clerk;
import com.github.arrivedbog593.economycore.platform.menu.Counter;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;

import java.util.function.BiConsumer;
import java.util.function.Supplier;

public final class EconomyEntities {

    public static final Supplier<EntityType<Clerk>> EXCHANGE_CLERK = clerk("exchange_clerk", Counter.EXCHANGE);

    public static final Supplier<EntityType<Clerk>> SHOP_CLERK = clerk("shop_clerk", Counter.SHOP);

    public static final Supplier<EntityType<Clerk>> BANKER = clerk("banker", Counter.BANK);

    /** A player's size and eye height, since a clerk wears a player's skin. */
    private static Supplier<EntityType<Clerk>> clerk(String id, Counter counter) {
        return Loader.INSTANCE.register(BuiltInRegistries.ENTITY_TYPE, id, () -> EntityType.Builder
                .<Clerk>of((type, level) -> new Clerk(type, level, counter), MobCategory.MISC)
                .sized(0.6F, 1.8F)
                .eyeHeight(1.62F)
                .fireImmune()
                .clientTrackingRange(10)
                .build(id));
    }

    private EconomyEntities() {
    }

    /** Registers them, by loading this class. */
    public static void init() {
    }

    /** Each clerk's attributes, handed to the loader's own registry of them. */
    public static void attributes(BiConsumer<EntityType<? extends LivingEntity>, AttributeSupplier> sink) {
        sink.accept(EXCHANGE_CLERK.get(), Mob.createMobAttributes().build());
        sink.accept(SHOP_CLERK.get(), Mob.createMobAttributes().build());
        sink.accept(BANKER.get(), Mob.createMobAttributes().build());
    }
}
