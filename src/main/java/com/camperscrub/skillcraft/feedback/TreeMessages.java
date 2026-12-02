package com.camperscrub.skillcraft.feedback;

import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.tree.BuyResult;
import com.camperscrub.skillcraft.tree.Capstone;
import com.camperscrub.skillcraft.tree.RespecResult;
import com.camperscrub.skillcraft.tree.SkillTree;
import com.camperscrub.skillcraft.tree.SkillTrees;
import com.camperscrub.skillcraft.tree.TreeNode;
import com.camperscrub.skillcraft.tree.TreeRules;
import com.camperscrub.skillcraft.tree.TreeService;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;

import java.util.Optional;

/** The text shown after buying a node, a respec, or unlocking a capstone. */
public final class TreeMessages {

    private TreeMessages() {
    }

    /**
     * What happened when {@code player} tried to buy {@code nodeId}: "✦ Rich Veins 2/5" on
     * success, otherwise the first rule that stopped it, in red. Call after {@link TreeService#buy}.
     */
    public static Component buy(TreeService trees, Player player, Skill skill, String nodeId, BuyResult result) {
        SkillTree tree = SkillTrees.of(skill);
        if (result == BuyResult.UNKNOWN_NODE) {
            return Component.translatable("skillcraft.tree.unknown", nodeId).withStyle(ChatFormatting.RED);
        }
        TreeNode node = tree.node(nodeId).orElseThrow();
        MutableComponent name = nodeName(tree, nodeId);
        MutableComponent message = switch (result) {
            case OK -> Component.translatable("skillcraft.tree.bought",
                    name, trees.rank(player, skill, nodeId), node.maxRank()).withStyle(ChatFormatting.GREEN);
            case UNKNOWN_NODE -> throw new IllegalStateException("handled above");
            case MAX_RANK -> Component.translatable("skillcraft.tree.max_rank", name);
            case LEVEL_TOO_LOW -> Component.translatable("skillcraft.tree.level_too_low",
                    name, Component.translatable(skill.translationKey()), node.minLevel());
            case NEEDS_PARENT -> Component.translatable("skillcraft.tree.needs_parent",
                    name, nodeName(tree, node.parent().orElseThrow()));
            case LOCKED_BY_CHOICE -> Component.translatable("skillcraft.tree.locked_by_choice",
                    name, nodeName(tree, node.excludes().orElseThrow()));
            case NOT_ENOUGH_POINTS -> Component.translatable("skillcraft.tree.not_enough_points",
                    name, node.costPerRank(), Math.max(trees.pointsAvailable(player, skill), 0));
        };
        return result.ok() ? message : message.withStyle(ChatFormatting.RED);
    }

    /** What happened after a respec; {@code refunded} is the points spent before it. */
    public static Component respec(Skill skill, RespecResult result, int refunded) {
        Component skillName = SkillStyle.name(skill);
        return switch (result) {
            case OK -> Component.translatable("skillcraft.tree.respec", skillName, refunded)
                    .withStyle(ChatFormatting.GREEN);
            case NOTHING_TO_REFUND -> Component.translatable("skillcraft.tree.respec_nothing", skillName)
                    .withStyle(ChatFormatting.RED);
            case NOT_ENOUGH_XP -> Component.translatable("skillcraft.tree.respec_cost",
                    String.format("%,d", TreeRules.respecXpCost()), TreeRules.respecLevelsWorth())
                    .withStyle(ChatFormatting.RED);
        };
    }

    /**
     * What happened after switching a perk: "Sawmill: on" in green or "Sawmill: off" in gray, or in
     * red that it can't be switched. {@code on} is {@link TreeService#toggle}'s answer.
     */
    public static Component toggle(Skill skill, String nodeId, Optional<Boolean> on) {
        SkillTree tree = SkillTrees.of(skill);
        if (tree.node(nodeId).isEmpty()) {
            return Component.translatable("skillcraft.tree.unknown", nodeId).withStyle(ChatFormatting.RED);
        }
        MutableComponent name = nodeName(tree, nodeId);
        if (on.isEmpty()) {
            return Component.translatable("skillcraft.tree.not_switchable", name).withStyle(ChatFormatting.RED);
        }
        return on.get()
                ? Component.translatable("skillcraft.tree.switched_on", name).withStyle(ChatFormatting.GREEN)
                : Component.translatable("skillcraft.tree.switched_off", name).withStyle(ChatFormatting.GRAY);
    }

    /** "✦ Vein Miner unlocked!" in gold. */
    public static Component capstoneUnlocked(SkillTree tree, Capstone capstone) {
        return Component.translatable("skillcraft.tree.capstone_unlocked", nodeName(tree, capstone.id()))
                .withStyle(ChatFormatting.GOLD);
    }

    /** A node's or capstone's display name, such as "Rich Veins". */
    public static MutableComponent nodeName(SkillTree tree, String id) {
        return Component.translatable(tree.translationKey(id));
    }
}
