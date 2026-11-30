package com.github.arrivedbog593.economycore;

import com.github.arrivedbog593.economycore.platform.registry.EconomyBlockEntities;
import com.github.arrivedbog593.economycore.platform.registry.EconomyBlocks;
import com.github.arrivedbog593.economycore.platform.registry.EconomyCreativeTabs;
import com.github.arrivedbog593.economycore.platform.registry.EconomyEntities;
import com.github.arrivedbog593.economycore.platform.registry.EconomyItems;
import com.github.arrivedbog593.economycore.platform.registry.EconomyMenus;
import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

/**
 * The mod, on whichever loader runs it.
 * <p>
 * EconomyCore is the money other mods build on: every player's account in
 * credits, the exchange that turns any item into credits and back, the shop,
 * and the staff list that may run them. It knows nothing about what those
 * mods do with it — a casino, an auction house — and takes nothing from
 * them; they depend on it, never the other way round.
 * <p>
 * Each loader has its own entry point ({@code neoforge.EconomyCoreNeoForge},
 * {@code fabric.EconomyCoreFabric}) that calls {@link #init()} and then
 * hands its events to {@code platform.EconomyLifecycle}.
 */
public final class EconomyCore {

    /**
     * Registry namespace and assets folder. Changing it breaks saved worlds
     * and every mod and datapack written against this one.
     */
    public static final String MOD_ID = "economycore";

    public static final Logger LOG = LogUtils.getLogger();

    private EconomyCore() {
    }

    /**
     * Registers the blocks, items, entities, block entities, menus and the
     * creative tab, in that order: each may name an entry of the ones before.
     */
    public static void init() {
        EconomyBlocks.init();
        EconomyItems.init();
        EconomyEntities.init();
        EconomyBlockEntities.init();
        EconomyMenus.init();
        EconomyCreativeTabs.init();
    }
}
