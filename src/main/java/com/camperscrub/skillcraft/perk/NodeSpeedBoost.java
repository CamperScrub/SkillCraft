package com.camperscrub.skillcraft.perk;

import com.camperscrub.skillcraft.ability.BreakSpeedBoost;
import com.camperscrub.skillcraft.skill.NodeRef;
import com.camperscrub.skillcraft.tree.TreeService;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.DoubleSupplier;

/**
 * A tree node that breaks blocks faster per rank with the right tool: Swift Strikes (+5% per rank
 * with a pickaxe), and the other skills' speed nodes.
 *
 * <p>Registered once in common code. The tree attachment syncs to its own player's client, so the
 * server and client work out the same speed and mining never stutters.
 */
public final class NodeSpeedBoost implements BreakSpeedBoost {

    private final TreeService trees;
    private final NodeRef node;
    private final DoubleSupplier speedPerRank;
    private final TagKey<Item> tools;
    private final TagKey<Block> blocks;

    public NodeSpeedBoost(TreeService trees, NodeRef node, DoubleSupplier speedPerRank, TagKey<Item> tools,
                          TagKey<Block> blocks) {
        this.trees = trees;
        this.node = node;
        this.speedPerRank = speedPerRank;
        this.tools = tools;
        this.blocks = blocks;
    }

    @Override
    public float multiplier(Player player, BlockState state) {
        if (!player.getMainHandItem().is(tools) || !state.is(blocks)) {
            return 1;
        }
        return (float) (1 + speedPerRank.getAsDouble() * trees.rank(player, node));
    }
}
