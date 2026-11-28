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
     * <p>EXERCISE 2. A breadth-first search:
     * <ol>
     *   <li>Make a {@code Queue<BlockPos>} (an {@code ArrayDeque}) holding {@code start}, a
     *       {@code Set<BlockPos>} of positions already seen (also holding {@code start}), and the
     *       result list.</li>
     *   <li>While the queue isn't empty and the result has fewer than {@code cap} logs: take the
     *       next position, add it to the result, then look at its 26 neighbours. Any neighbour not
     *       yet seen and for which {@code isLog.test(neighbour)} is true gets marked seen and
     *       added to the queue.</li>
     * </ol>
     * Neighbours: three nested loops for dx, dy and dz from -1 to 1, skipping (0, 0, 0), with
     * {@code pos.offset(dx, dy, dz)}. {@code start} is always included; it's the log just chopped.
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