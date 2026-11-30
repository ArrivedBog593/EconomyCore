package com.github.arrivedbog593.economycore.loader;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Takes the economy's payloads and their handlers, for the running loader to
 * register its own way. See {@code platform.network.EconomyPayloads}.
 */
public interface PayloadRegistrar {

    /** A payload the server sends and the client handles. */
    <T extends CustomPacketPayload> void playToClient(CustomPacketPayload.Type<T> type,
                                                      StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
                                                      Handler<T> handler);

    /** A payload the client sends and the server handles. */
    <T extends CustomPacketPayload> void playToServer(CustomPacketPayload.Type<T> type,
                                                      StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
                                                      Handler<T> handler);

    @FunctionalInterface
    interface Handler<T> {
        void handle(T payload, PayloadContext context);
    }
}
