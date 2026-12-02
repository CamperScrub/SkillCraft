package com.camperscrub.skillcraft.skill.woodcutting;

import com.camperscrub.skillcraft.drops.ConnectedBlocks;
import net.minecraft.core.BlockPos;

import java.util.List;
import java.util.function.Predicate;

/** Finds the logs of a tree. Knows nothing about Minecraft blocks: it's told which positions are logs. */
public final class TreeSearch {

    private TreeSearch() {
    }

    /**
     * Every log connected to {@code start} (in any of the 26 directions, since acacia, cherry and
     * dark oak branches join their trunks diagonally), nearest first, stopping once {@code cap}
     * logs are found. {@code start} itself comes first: it's the log just chopped.
     */
    public static List<BlockPos> connectedLogs(BlockPos start, Predicate<BlockPos> isLog, int cap) {
        return ConnectedBlocks.find(start, isLog, cap);
    }
}
