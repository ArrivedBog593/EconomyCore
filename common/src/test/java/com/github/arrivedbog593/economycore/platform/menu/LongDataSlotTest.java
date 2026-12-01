package com.github.arrivedbog593.economycore.platform.menu;

import com.github.arrivedbog593.economycore.engine.CreditAccount;
import net.minecraft.world.inventory.DataSlot;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntUnaryOperator;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LongDataSlotTest {

    /** Vanilla's packet, which Fabric sends: each slot as a short, read back signed. */
    private static final IntUnaryOperator AS_SHORT = value -> (short) value;

    /** NeoForge's own packet: the whole int. */
    private static final IntUnaryOperator AS_INT = value -> value;

    @Test
    void aBalanceReachesTheClientWholeOnFabric() {
        for (long value : new long[]{0, 1, 32_767, 32_768, 65_535, 65_536, 98_000,
                2_147_483_648L, CreditAccount.MAX_BALANCE, Long.MAX_VALUE, -1}) {
            assertEquals(value, sent(value, AS_SHORT), "as shorts: " + value);
        }
    }

    @Test
    void andOnNeoForge() {
        for (long value : new long[]{0, 98_000, CreditAccount.MAX_BALANCE, Long.MAX_VALUE}) {
            assertEquals(value, sent(value, AS_INT), "as ints: " + value);
        }
    }

    /** Sets the value on a server copy and copies each part to a client copy as the packet would. */
    private static long sent(long value, IntUnaryOperator packet) {
        LongDataSlot server = new LongDataSlot();
        LongDataSlot client = new LongDataSlot();
        List<DataSlot> serverParts = new ArrayList<>();
        List<DataSlot> clientParts = new ArrayList<>();
        server.addTo(serverParts::add);
        client.addTo(clientParts::add);

        server.set(value);
        for (int i = 0; i < serverParts.size(); i++) {
            clientParts.get(i).set(packet.applyAsInt(serverParts.get(i).get()));
        }
        return client.get();
    }
}
