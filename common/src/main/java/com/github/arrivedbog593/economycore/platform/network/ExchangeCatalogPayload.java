package com.github.arrivedbog593.economycore.platform.network;

import com.github.arrivedbog593.economycore.EconomyCore;
import com.github.arrivedbog593.economycore.loader.PayloadContext;
import com.github.arrivedbog593.economycore.platform.EconomyEvents;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * The list of convertible items and their values, sent to a player as they
 * open an exchange.
 * <p>
 * Sent rather than assumed because the table is edited live with commands: a
 * client that cached it at login would show yesterday's prices. Sending it on
 * open is a few hundred bytes and always current.
 * <p>
 * This is public information — it is what the exchange displays — so there is
 * nothing to redact here. Payloads carrying game state will not be so simple.
 *
 * @param entries item id and what one of it is worth, dearest-first
 */
public record ExchangeCatalogPayload(List<Entry> entries) implements CustomPacketPayload {

    public static final Type<ExchangeCatalogPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(EconomyCore.MOD_ID, "exchange_catalog"));

    /**
     * One convertible item, priced in both directions.
     * <p>
     * Two figures rather than one, because the exchange stopped being
     * symmetrical the moment a buyback surcharge existed. Sending only the
     * sale value left the screen quoting the price of selling a diamond next
     * to a button that buys one, which is the single place a wrong number
     * does the most damage.
     *
     * @param itemId       what is being priced
     * @param value        credits paid for handing one in
     * @param buyback      credits charged for taking one out, surcharge
     *                     included
     * @param fromDatapack whether the price came from a datapack rather than
     *                     from an operator. The customer's screen has no use
     *                     for this; the administration screen does, since a
     *                     datapack price cannot be removed, only overridden
     */
    public record Entry(String itemId, long value, long buyback, boolean fromDatapack) {
        public static final StreamCodec<ByteBuf, Entry> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, Entry::itemId,
                ByteBufCodecs.VAR_LONG, Entry::value,
                ByteBufCodecs.VAR_LONG, Entry::buyback,
                ByteBufCodecs.BOOL, Entry::fromDatapack,
                Entry::new);
    }

    public static final StreamCodec<RegistryFriendlyByteBuf, ExchangeCatalogPayload> STREAM_CODEC =
            StreamCodec.composite(
                    Entry.STREAM_CODEC.apply(ByteBufCodecs.list()), ExchangeCatalogPayload::entries,
                    ExchangeCatalogPayload::new);

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    /** Snapshots the live conversion table. Server side only. */
    public static ExchangeCatalogPayload current() {
        List<Entry> entries = new ArrayList<>();
        var table = EconomyEvents.economy().table();
        for (String itemId : table.itemIds()) {
            table.valueOf(itemId).ifPresent(value -> entries.add(new Entry(
                    itemId, value, table.buybackUnit(itemId),
                    EconomyEvents.economy().isFromDatapack(itemId))));
        }
        entries.sort(Comparator
                .comparingLong(Entry::value).reversed()
                .thenComparing(Entry::itemId));
        return new ExchangeCatalogPayload(List.copyOf(entries));
    }

    /**
     * Handed to the client's holder for the screen to read.
     * <p>
     * Bounced onto the main thread by the context: payload handlers run on
     * the network thread, and touching client state from there is how race
     * conditions get shipped.
     */
    public static void handleOnClient(ExchangeCatalogPayload payload, PayloadContext context) {
        context.enqueueWork(() ->
                com.github.arrivedbog593.economycore.client.ClientExchangeState.accept(payload));
    }
}