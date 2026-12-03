package com.camperscrub.skillcraft.perk;

import com.camperscrub.skillcraft.data.PlacedBlockTracker;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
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

    /**
     * The positions in {@code candidates} a perk may break, in the same order: blocks in
     * {@code blocks} that no player placed, that hold no contents (a chest, suspicious sand) and
     * that can be broken at all.
     */
    public static List<BlockPos> breakable(Level level, Iterable<BlockPos> candidates, TagKey<Block> blocks,
                                           PlacedBlockTracker placedBlocks) {
        List<BlockPos> found = new ArrayList<>();
        for (BlockPos pos : candidates) {
            BlockState state = level.getBlockState(pos);
            if (state.is(blocks) && !state.hasBlockEntity() && state.getDestroySpeed(level, pos) >= 0
                    && !placedBlocks.isPlaced(level, pos)) {
                found.add(pos);
            }
        }
        return found;
    }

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
