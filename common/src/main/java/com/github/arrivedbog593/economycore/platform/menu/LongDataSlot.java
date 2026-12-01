package com.github.arrivedbog593.economycore.platform.menu;

import net.minecraft.world.inventory.DataSlot;

import java.util.function.Consumer;

/**
 * A long a menu keeps in step with the client, in four data slots of 16 bits.
 * <p>
 * Vanilla sends a data slot as a short, whatever int it holds. NeoForge sends
 * the whole int when the client has NeoForge too; Fabric sends vanilla's
 * short. Halves of 32 bits came through on NeoForge only: on Fabric a purse
 * of 98,000 read 32,464, what is left of it after its top bits are cut off.
 * Sixteen bits fit in a short on every loader, so no part loses any.
 */
final class LongDataSlot {

    private static final int PARTS = 4;
    private static final int BITS = 16;
    private static final int MASK = 0xFFFF;

    /** Lowest 16 bits first. */
    private final DataSlot[] parts = new DataSlot[PARTS];

    LongDataSlot() {
        for (int i = 0; i < PARTS; i++) {
            parts[i] = DataSlot.standalone();
        }
    }

    /** Hands each part to the menu's {@code addDataSlot}, which only the menu can call. */
    void addTo(Consumer<DataSlot> menu) {
        for (DataSlot part : parts) {
            menu.accept(part);
        }
    }

    long get() {
        long value = 0;
        for (int i = PARTS - 1; i >= 0; i--) {
            // The client reads each part back as a signed short; the mask
            // drops the sign it gained on the way.
            value = (value << BITS) | (parts[i].get() & MASK);
        }
        return value;
    }

    void set(long value) {
        for (DataSlot part : parts) {
            part.set((int) (value & MASK));
            value >>>= BITS;
        }
    }
}
