package com.camperscrub.skillcraft.perk;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.function.Predicate;

/**
 * Breaks extra blocks for a perk (Vein Miner, Tunnel Bore, Detonate) exactly as if the player had
 * mined each one: through their own game mode, so every block gives normal XP, Yield, Lucky
 * Strike and drops (Fortune and Silk Touch apply), costs tool durability, respects spawn
 * protection and fires the usual events.
 *
 * <p>One instance is shared by every perk. While it's breaking, {@link #isBreaking()} is true, so
 * the extra breaks never set off a chain of their own (a Tunnel Bore block starting a Vein Miner).
 * Server thread only.
 */
public final class ChainBreaker {

    private boolean breaking;

    /** True while a chain is breaking blocks. Perks that start chains should skip those breaks. */
    public boolean isBreaking() {
        return breaking;
    }

    /**
     * Breaks {@code positions} in order, stopping early if {@code toolStillUsable} fails for the
     * held item (the tool broke or was swapped out). Does nothing if a chain is already running.
     *
     * @return how many blocks actually broke
     */
    public int breakAll(ServerPlayer player, List<BlockPos> positions, Predicate<ItemStack> toolStillUsable) {
        if (breaking) {
            return 0;
        }
        breaking = true;
        int broken = 0;
        try {
            for (BlockPos pos : positions) {
                if (!toolStillUsable.test(player.getMainHandItem())) {
                    break;
                }
                if (player.gameMode.destroyBlock(pos)) {
                    broken++;
                }
            }
        } finally {
            breaking = false;
        }
        return broken;
    }
}
