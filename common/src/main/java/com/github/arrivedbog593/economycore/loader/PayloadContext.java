package com.github.arrivedbog593.economycore.loader;

import net.minecraft.world.entity.player.Player;

/** Where a payload came from, as each loader hands it to the payload's handler. */
public interface PayloadContext {

    /** The player who sent it, on the server; the client's own player, on the client. */
    Player player();

    /** Runs the task on the game's main thread, where the world may be touched. */
    void enqueueWork(Runnable task);
}
