package com.camperscrub.skillcraft.perk;

import com.camperscrub.skillcraft.skill.NodeRef;
import com.camperscrub.skillcraft.tree.TreeService;
import com.camperscrub.skillcraft.yield.YieldSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.DoubleSupplier;

/**
 * A tree node that adds Yield per rank on some blocks: Rich Veins (+5 on ores), Gem Sense (+10 on
 * gem ores), Deepslate Riches (+10 on deepslate ores) and the other skills' Yield nodes.
 */
public final class NodeYield implements YieldSource {

    private final TreeService trees;
    private final NodeRef node;
    private final DoubleSupplier yieldPerRank;
    private final TagKey<Block> blocks;

    public NodeYield(TreeService trees, NodeRef node, DoubleSupplier yieldPerRank, TagKey<Block> blocks) {
        this.trees = trees;
        this.node = node;
        this.yieldPerRank = yieldPerRank;
        this.blocks = blocks;
    }

    @Override
    public double yieldFor(ServerPlayer player, BlockState state) {
        if (!state.is(blocks)) {
            return 0;
        }
        return trees.rank(player, node) * yieldPerRank.getAsDouble();
    }
}
