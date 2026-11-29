package com.camperscrub.skillcraft.skill.woodcutting;

import net.minecraft.core.BlockPos;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.function.Predicate;

/** Finds the logs of a tree. Knows nothing about Minecraft blocks: it's told which positions are logs. */
public final class TreeSearch {

    private TreeSearch() {
    }

    /**
     * Every log connected to {@code start}, found by spreading outward one block at a time,
     * stopping once {@code cap} logs are found. {@code start} itself comes first.
     *
     * <p>"Connected" means touching in any of the 26 directions (faces, edges and corners),
     * because acacia, cherry and dark oak branches join their trunks diagonally.
     *
     * <p>A breadth-first search, so logs fewer steps from the chop come first and a capped
     * search keeps the ones nearest it. {@code start} is always included: it's the log just
     * chopped.
     */
    public static List<BlockPos> connectedLogs(BlockPos start, Predicate<BlockPos> isLog, int cap) {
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
                        if (dx == 0 && dy ==0 && dz == 0) {
                            continue;
                        }
                        BlockPos neighbour = pos.offset(dx, dy, dz);
                        // seen.add is false for repeats, so each position is tested once
                        if (seen.add(neighbour) && isLog.test(neighbour)) {
                            queue.add(neighbour);
                        }
                    }
                }
            }
        }
        return result;
    }
}