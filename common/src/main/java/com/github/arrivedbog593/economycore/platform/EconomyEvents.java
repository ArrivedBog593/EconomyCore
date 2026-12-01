package com.github.arrivedbog593.economycore.platform;

import com.github.arrivedbog593.economycore.api.Pocket;
import com.github.arrivedbog593.economycore.api.TransactionType;
import com.github.arrivedbog593.economycore.platform.command.BankCommands;
import com.github.arrivedbog593.economycore.platform.command.CounterCommands;
import com.github.arrivedbog593.economycore.platform.command.CreditCommands;
import com.github.arrivedbog593.economycore.platform.command.EconomyCommands;
import com.github.arrivedbog593.economycore.platform.command.HelpCommands;
import com.github.arrivedbog593.economycore.platform.command.StaffCommands;
import com.github.arrivedbog593.economycore.platform.registry.EconomyItems;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.world.item.ItemStack;

import java.util.UUID;

/**
 * Wires the economy into the server lifecycle. Each loader calls these from
 * its own events, through {@link EconomyLifecycle}.
 * <p>
 * The ordering is the part that matters, and it is not obvious:
 * <ul>
 *   <li>{@link #conversionTable()} is read with the server's data, but
 *       recipes are still being rebuilt at that point.</li>
 *   <li>{@link #onServerStarted} is the first moment recipes exist, so the
 *       initial exploit check happens there. Crash recovery also runs here,
 *       and must come before the log is rotated, since rotation archives the
 *       very file recovery reads; what it recovered is saved before that.</li>
 *   <li>{@link #onDataReloaded} comes once a {@code /reload} has finished.
 *       Any mod that ships recipes as data — including ones that let admins
 *       edit recipes on a live server — can change the crafting graph out
 *       from under a validated table, so the check runs again.</li>
 * </ul>
 */
public final class EconomyEvents {

    private static final ConversionTableLoader LOADER = new ConversionTableLoader();
    private static final EconomyManager MANAGER =
            new EconomyManager(LOADER, EconomyManager.LoopPolicy.DISABLE_ITEM);

    private static TransactionLog transactionLog;

    private EconomyEvents() {
    }

    public static EconomyManager economy() {
        return MANAGER;
    }

    /**
     * Writes a movement to the log and advances the saved sequence in one
     * step.
     * <p>
     * These two must never drift apart, and this method exists, so they
     * cannot. The sequence lives in the same file as the balances, so both
     * reach disk in the same save: any line numbered above it is by
     * definition a movement that did not survive, which is exactly what
     * recovery replays.
     * <p>
     * Logging without advancing the sequence is the subtle version of the
     * bug. The balances save correctly, the sequence stays behind, and the
     * next start replays movements that were already applied — silently
     * doubling them. Never call {@code transactionLog().record(...)}
     * directly; always come through here.
     */
    public static void record(CreditStorage storage, TransactionType type, UUID owner,
                              long delta, long balance, String detail) {
        record(storage, type, owner, Pocket.PURSE, delta, balance, detail);
    }

    /** The same, for a movement of a given pocket. */
    public static void record(CreditStorage storage, TransactionType type, UUID owner, Pocket pocket,
                              long delta, long balance, String detail) {
        if (transactionLog == null) {
            return;
        }
        long sequence = transactionLog.record(type, owner, pocket, delta, balance, detail);
        storage.setLastSequence(sequence);
    }

    /** Reads the conversion JSON with the rest of the server's data. */
    public static PreparableReloadListener conversionTable() {
        return LOADER;
    }

    public static void onServerStarted(MinecraftServer server) {
        // Belt and braces with the clear on shutdown: a crash never runs the
        // stop hook, and a stale promise would hold a player's credits with
        // nothing left to release them.
        Commitments.wipe();
        CreditStorage storage = CreditStorage.get(server);

        // Recovery first: it reads the previous run's log, which opening the
        // new one archives.
        TransactionRecovery.Report report = TransactionRecovery.run(server, storage);
        if (report.scanned() > 0) {
            // Written to disk now, before the log that holds them is archived.
            // Left for the next world save, the recovered balances lived only
            // in memory for up to five minutes, and a second crash in that
            // window found them in neither place: the new log starts after
            // them, and recovery never reads an archived one.
            storage.setDirty();
            server.overworld().getDataStorage().save();
        }
        transactionLog = TransactionLog.open(server, storage.lastSequence());

        listMerchantPass(server);
        MANAGER.rebuild(server);
    }

    /** What the pass is first listed at, switched off, until the owner prices it. */
    private static final long PASS_LISTING_PRICE = 100_000;

    /**
     * Puts the merchant's pass in the shop the first time a world starts with
     * this version: switched off, at a placeholder price, so the owner finds
     * it there and decides whether to sell it, for how much and how many. Once
     * only: removing it from the shop keeps it removed.
     */
    private static void listMerchantPass(MinecraftServer server) {
        EconomyData data = EconomyData.get(server);
        if (data.passListed()) {
            return;
        }
        int number = data.addShopEntry(new ItemStack(EconomyItems.MERCHANT_PASS.get()), PASS_LISTING_PRICE);
        data.updateShopEntry(number, entry -> entry.withEnabled(false));
        data.setPassListed();
    }

    /**
     * Revalidates after a datapack reload.
     * <p>
     * Only once a {@code /reload} completes. The loaders also sync data to
     * each player as they join, and that is no change: rebuilding on every
     * login would scan every recipe in the game each time somebody connects.
     */
    public static void onDataReloaded(MinecraftServer server) {
        MANAGER.rebuild(server);
    }

    public static void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher) {
        HelpCommands.register(dispatcher);
        BankCommands.register(dispatcher);
        CreditCommands.register(dispatcher);
        CounterCommands.register(dispatcher);
        EconomyCommands.register(dispatcher);
        StaffCommands.register(dispatcher);
    }

    public static void onServerStopping(MinecraftServer server) {
        // Promises cannot outlive whatever made them, and nothing that makes
        // them is saved. Left behind, they would hold credits in the next world
        // opened in the same process — the registry is static, so a
        // single-player session carries it across.
        Commitments.wipe();
        CreditStorage storage = CreditStorage.get(server);

        if (transactionLog != null) {
            storage.setLastSequence(transactionLog.currentSequence());
            transactionLog.close();
            transactionLog = null;
        }
        storage.setDirty();
        EconomyData.get(server).setDirty();
    }
}
