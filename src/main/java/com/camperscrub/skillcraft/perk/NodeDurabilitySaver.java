package com.camperscrub.skillcraft.perk;

import java.util.function.DoubleSupplier;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.tree.TreeService;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * A tree node that saves durability on one kind of tool: Hardened Picks (15% per rank on
 * pickaxes), and the other skills' Hardened nodes.
 */
public final class NodeDurabilitySaver implements DurabilitySaver {

    private final TreeService trees;
    private final Skill skill;
    private final String node;
    private final DoubleSupplier chancePerRank;
    private final TagKey<Item> tools;

    public NodeDurabilitySaver(TreeService trees, Skill skill, String node, DoubleSupplier chancePerRank, TagKey<Item> tools) {
        this.trees = trees;
        this.skill = skill;
        this.node = node;
        this.chancePerRank = chancePerRank;
        this.tools = tools;
    }

    @Override
    public double saveChance(ServerPlayer player, ItemStack stack) {
        if (!stack.is(tools)) {
            return 0;
        }
        return trees.rank(player, skill, node) * chancePerRank.getAsDouble();
    }
}
