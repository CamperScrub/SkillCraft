package com.camperscrub.skillcraft.perk;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * A perk used by pressing the active key (V by default): Detonate with a pickaxe, and later Hurl,
 * Ground Pound and Whirlwind. Which one runs depends on the held tool.
 */
public interface KeyActive {

    /** True if holding {@code held} uses this active and the player owns it. */
    boolean usableWith(ServerPlayer player, ItemStack held);

    /** The player pressed the key. The active checks its own cooldown and shows any messages. */
    void use(ServerPlayer player);
}
