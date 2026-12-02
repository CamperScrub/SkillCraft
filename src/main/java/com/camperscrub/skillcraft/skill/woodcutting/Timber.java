package com.camperscrub.skillcraft.skill.woodcutting;

import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.tree.TreeService;
import com.camperscrub.skillcraft.yield.YieldSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;

/** Woodcutting's level 500 capstone: +50 Yield on logs that Sweep (or Forest Walker) breaks, not on the chopped one. */
public final class Timber implements YieldSource {

    private final TreeService trees;
    private final SweepHandler sweep;

    public Timber(TreeService trees, SweepHandler sweep) {
        this.trees = trees;
        this.sweep = sweep;
    }

    @Override
    public double yieldFor(ServerPlayer player, BlockState state) {
        if (!sweep.isSweeping() || !state.is(WoodcuttingTags.WOODCUTTING_YIELD)
                || !trees.hasCapstone(player, Skill.WOODCUTTING, WoodcuttingNodes.TIMBER)) {
            return 0;
        }
        return WoodcuttingNodes.timberYield();
    }
}
