package com.github.arrivedbog593.economycore.platform.menu;

import com.github.arrivedbog593.economycore.api.Pocket;
import com.github.arrivedbog593.economycore.platform.Commitments;
import com.github.arrivedbog593.economycore.platform.CreditStorage;
import com.github.arrivedbog593.economycore.platform.registry.EconomyMenus;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

/**
 * The banker's window: a player's purse and savings, and the two ways
 * between them.
 * <p>
 * No slots at all. Nothing but numbers changes hands here, so the window is a
 * menu only for what menus give for free: closing when the player walks away
 * from the banker, and the numbers kept in step every tick. The moving itself
 * arrives as {@code BankActionPayload} and goes through {@code PersonalBank},
 * the same as {@code /credits deposit}.
 * <p>
 * Data slots are written on the server only, since the client's copy of this
 * class has no access to the credit store and would zero them.
 */
public class BankMenu extends AbstractContainerMenu {

    private final MenuAnchor anchor;
    private final Player player;

    /** Longs, each in a {@link LongDataSlot} so it reaches the client whole. */
    private final LongDataSlot purse = new LongDataSlot();
    private final LongDataSlot savings = new LongDataSlot();
    private final LongDataSlot committed = new LongDataSlot();

    /** Client-side constructor; only the server asks whether the window may stay open. */
    public BankMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, MenuAnchor.ANYWHERE);
    }

    public BankMenu(int containerId, Inventory inventory, MenuAnchor anchor) {
        super(EconomyMenus.BANK.get(), containerId);
        this.player = inventory.player;
        this.anchor = anchor;
        for (LongDataSlot value : new LongDataSlot[]{purse, savings, committed}) {
            value.addTo(this::addDataSlot);
        }
        refresh();
    }

    public long purse() {
        return purse.get();
    }

    public long savings() {
        return savings.get();
    }

    /** What the purse holds that can go into savings: all of it but what is promised at a table. */
    public long free() {
        return Math.max(0L, purse() - committed.get());
    }

    /** Whether this is the server's copy, the one that may act. */
    public boolean isServerSide() {
        return !player.level().isClientSide && player.level().getServer() != null;
    }

    private void refresh() {
        if (!isServerSide()) {
            return;
        }
        CreditStorage storage = CreditStorage.get(player.level().getServer());
        purse.set(storage.balanceOf(player.getUUID()));
        savings.set(storage.balanceOf(player.getUUID(), Pocket.SAVINGS));
        committed.set(Commitments.players().committedBy(player.getUUID()));
    }

    @Override
    public void broadcastChanges() {
        refresh();
        super.broadcastChanges();
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player who, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(@NotNull Player who) {
        return anchor.stillValid(who);
    }
}
