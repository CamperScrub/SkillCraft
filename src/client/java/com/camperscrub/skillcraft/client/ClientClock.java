package com.camperscrub.skillcraft.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

/**
 * A tick count for timing things the server sends (ability and V-perk cooldowns, outlines).
 *
 * <p>The level's game time can't be used for this: it starts at 0 when you join and then jumps
 * to the world's real time when the server's first time update arrives. A cooldown received on
 * join, before that update, would look already over. This counts level ticks instead, so it only
 * moves forward and, like the server, stops while a singleplayer game is paused.
 */
public final class ClientClock {

    private static long ticks;

    private ClientClock() {
    }

    public static void register() {
        ClientTickEvents.END_LEVEL_TICK.register(level -> ticks++);
    }

    public static long now() {
        return ticks;
    }
}
