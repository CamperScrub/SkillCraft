package com.camperscrub.skillcraft.drops;

import net.minecraft.core.BlockPos;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Finds a clump of matching blocks: a tree's logs, an ore vein. Knows nothing about Minecraft
 * blocks: it's told which positions match.
 */
public final class ConnectedBlocks {

    private ConnectedBlocks() {
    }

    /**
     * Every matching position connected to {@code start}, found by spreading outward one block at
     * a time, stopping once {@code cap} are found. {@code start} itself always comes first.
     *
     * <p>"Connected" means touching in any of the 26 directions (faces, edges and corners): tree
     * branches and ore veins both join diagonally.
     *
     * <p>A breadth-first search, so positions fewer steps from {@code start} come first and a
     * capped search keeps the ones nearest it.
     */
    public static List<BlockPos> find(BlockPos start, Predicate<BlockPos> matches, int cap) {
        Queue<BlockPos> queue = new ArrayDeque<>();
        Set<BlockPos> seen = new HashSet<>();
        List<BlockPos> result = new ArrayList<>();
        queue.add(start);
        seen.add(start);

        while (!queue.isEmpty() && result.size() < cap) {
            BlockPos pos = queue.remove();
            result.add(pos);

            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        if (dx == 0 && dy == 0 && dz == 0) {
                            continue;
                        }
                        BlockPos neighbour = pos.offset(dx, dy, dz);
                        // seen.add is false for repeats, so each position is tested once
                        if (seen.add(neighbour) && matches.test(neighbour)) {
                            queue.add(neighbour);
                        }
                    }
                }
            }
        }
        return result;
    }
}
