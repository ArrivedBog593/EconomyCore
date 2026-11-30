package com.github.arrivedbog593.economycore.fabric;

import com.github.arrivedbog593.economycore.loader.PayloadContext;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;

/** The client's side of Fabric's network. Never loaded on a dedicated server. */
final class FabricClientNetwork {

    private FabricClientNetwork() {
    }

    static void send(CustomPacketPayload payload) {
        ClientPlayNetworking.send(payload);
    }

    /** A payload's receiver, on the client. */
    static PayloadContext context(ClientPlayNetworking.Context context) {
        return new PayloadContext() {
            @Override
            public Player player() {
                return context.player();
            }

            @Override
            public void enqueueWork(Runnable task) {
                context.client().execute(task);
            }
        };
    }
}
