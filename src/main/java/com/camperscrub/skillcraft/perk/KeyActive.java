package com.camperscrub.skillcraft.perk;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * A perk used by pressing the active key (V by default): Detonate, Hurl, Ground Pound and
 * Whirlwind. Which one runs depends on the held tool. {@link #info()} says which node it is and
 * how long its cooldown runs, for the HUD.
 */
public interface KeyActive {

    KeyActiveInfo info();

    /** True if holding {@code held} uses this active and the player owns it. */
    boolean usableWith(ServerPlayer player, ItemStack held);

    /** The player pressed the key. The active checks its own cooldown and shows any messages. */
    void use(ServerPlayer player);

    /** Ticks until the player can use it again: 0 if it's ready. {@code now} is the server's tick count. */
    long cooldownTicksLeft(ServerPlayer player, long now);

    /** Sets the player's cooldown to {@code ticks} from {@code now}, after they rejoin. */
    void restoreCooldown(ServerPlayer player, long now, long ticks);

    /** Drops the player's cooldown from memory when they leave (it's saved on them first). */
    void forget(ServerPlayer player);
}
