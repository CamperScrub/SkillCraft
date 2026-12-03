package com.camperscrub.skillcraft.util;

import net.fabricmc.fabric.api.entity.FakePlayer;
import net.minecraft.world.entity.player.Player;

/**
 * Tells real players from the "fake players" automation mods (Create's Deployer and the like) use
 * to break blocks and attack. Fake players earn no skill XP, own no tree nodes and never have a
 * super ability running, so machines can't farm levels or set off Vein Miner and Timber. Only fake
 * players built on Fabric API's {@link FakePlayer} can be recognised.
 */
public final class Players {

    private Players() {
    }

    public static boolean isFake(Player player) {
        return player instanceof FakePlayer;
    }
}
