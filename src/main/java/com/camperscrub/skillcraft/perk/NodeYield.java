package com.camperscrub.skillcraft.perk;

import java.util.function.DoubleSupplier;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.tree.TreeService;
import com.camperscrub.skillcraft.yield.YieldSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A tree node that adds Yield per rank on some blocks: Rich Veins (+5 on ores), Gem Sense (+10 on
 * gem ores), Deepslate Riches (+10 on deepslate ores) and the other skills' Yield nodes.
 */
public final class NodeYield implements YieldSource {

    private final TreeService trees;
    private final Skill skill;
    private final String node;
    private final DoubleSupplier yieldPerRank;
    private final TagKey<Block> blocks;

    public NodeYield(TreeService trees, Skill skill, String node, DoubleSupplier yieldPerRank, TagKey<Block> blocks) {
        this.trees = trees;
        this.skill = skill;
        this.node = node;
        this.yieldPerRank = yieldPerRank;
        this.blocks = blocks;
    }

    @Override
    public double yieldFor(ServerPlayer player, BlockState state) {
        if (!state.is(blocks)) {
            return 0;
        }
        return trees.rank(player, skill, node) * yieldPerRank.getAsDouble();
    }
}
