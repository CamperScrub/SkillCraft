package com.camperscrub.skillcraft.event;

import com.camperscrub.skillcraft.data.PlacedBlockTracker;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/**
 * Moves "placed by a player" marks along with blocks that pistons push or pull, so a placed
 * block can't be turned natural by moving it one block over.
 */
public final class PlacedBlockPistonHandler {

    private final PlacedBlockTracker placedBlocks;

    public PlacedBlockPistonHandler(PlacedBlockTracker placedBlocks) {
        this.placedBlocks = placedBlocks;
    }

    public void register() {
        BlocksPushedCallback.EVENT.register(this::onBlocksPushed);
    }

    /**
     * Updates the tracker for one piston move: every {@code from} and {@code destroyed} position
     * is unmarked, and {@code to.get(i)} is marked wherever {@code from.get(i)} was placed.
     *
     * <p>Which blocks were placed is worked out before anything changes. In a row of blocks, one
     * block moves into the spot another just left, so unmarking and marking as you go could wipe
     * one block's new mark with the next block's unmark, or give a natural block its neighbour's
     * mark.
     */
    void onBlocksPushed(Level level, List<BlockPos> from, List<BlockPos> to, List<BlockPos> destroyed) {
        List<Boolean> wasPlaced = new ArrayList<>();
        for (BlockPos pos : from) {
            wasPlaced.add(placedBlocks.isPlaced(level, pos));
        }
        for (BlockPos pos : from) {
            placedBlocks.unmark(level, pos);
        }
        for (BlockPos pos : destroyed) {
            placedBlocks.unmark(level, pos);
        }
        for (int i = 0; i < from.size(); i++) {
            if (wasPlaced.get(i)) {
                placedBlocks.markPlaced(level, to.get(i));
            }
        }
    }
}
