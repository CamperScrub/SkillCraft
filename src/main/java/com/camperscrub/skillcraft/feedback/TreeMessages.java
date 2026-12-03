package com.camperscrub.skillcraft.feedback;

import com.camperscrub.skillcraft.skill.NodeRef;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.tree.BuyResult;
import com.camperscrub.skillcraft.tree.Capstone;
import com.camperscrub.skillcraft.tree.RespecOutcome;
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
     * What happened when {@code player} tried to buy {@code ref}: "✦ Rich Veins 2/5" on
     * success, otherwise the first rule that stopped it, in red. Call after {@link TreeService#buy}.
     */
    public static Component buy(TreeService trees, Player player, NodeRef ref, BuyResult result) {
        SkillTree tree = SkillTrees.of(ref.skill());
        if (result == BuyResult.UNKNOWN_NODE) {
            return Component.translatable("skillcraft.tree.unknown", ref.id()).withStyle(ChatFormatting.RED);
        }
        TreeNode node = tree.node(ref.id()).orElseThrow();
        if (result.ok()) {
            return Component.translatable("skillcraft.tree.bought", nodeName(ref),
                    trees.rank(player, ref), node.maxRank()).withStyle(ChatFormatting.GREEN);
        }
        return refusal(tree, node, result, trees.pointsAvailable(player, ref.skill())).withStyle(ChatFormatting.RED);
    }

    /**
     * Why {@code node}'s next rank can't be bought, unstyled. Shared by the server's messages and
     * the tree screen's tooltips, so both always give the same reason.
     *
     * @param pointsAvailable the player's unspent points (can be below 0 after an admin lowered a level)
     * @throws IllegalArgumentException for OK and UNKNOWN_NODE, which aren't reasons
     */
    public static MutableComponent refusal(SkillTree tree, TreeNode node, BuyResult result, int pointsAvailable) {
        MutableComponent name = nodeName(tree, node.id());
        return switch (result) {
            case MAX_RANK -> Component.translatable("skillcraft.tree.max_rank", name);
            case LEVEL_TOO_LOW -> Component.translatable("skillcraft.tree.level_too_low",
                    name, Component.translatable(tree.skill().translationKey()), node.minLevel());
            case NEEDS_PARENT -> Component.translatable("skillcraft.tree.needs_parent",
                    name, nodeName(tree, node.parent().orElseThrow()));
            case LOCKED_BY_CHOICE -> Component.translatable("skillcraft.tree.locked_by_choice",
                    name, nodeName(tree, node.excludes().orElseThrow()));
            case NOT_ENOUGH_POINTS -> Component.translatable("skillcraft.tree.not_enough_points",
                    name, node.costPerRank(), Math.max(pointsAvailable, 0));
            case OK, UNKNOWN_NODE -> throw new IllegalArgumentException("Not a reason to refuse: " + result);
        };
    }

    /** What happened after a respec. */
    public static Component respec(Skill skill, RespecOutcome outcome) {
        Component skillName = SkillStyle.name(skill);
        return switch (outcome.result()) {
            case OK -> Component.translatable("skillcraft.tree.respec", skillName, outcome.refunded())
                    .withStyle(ChatFormatting.GREEN);
            case NOTHING_TO_REFUND -> Component.translatable("skillcraft.tree.respec_nothing", skillName)
                    .withStyle(ChatFormatting.RED);
            case NOT_ENOUGH_XP -> Component.translatable("skillcraft.tree.respec_cost",
                    Numbers.grouped(TreeRules.respecXpCost()), TreeRules.respecLevelsWorth())
                    .withStyle(ChatFormatting.RED);
        };
    }

    /**
     * What happened after switching a perk: "Sawmill: on" in green or "Sawmill: off" in gray, or in
     * red that it can't be switched. {@code on} is {@link TreeService#toggle}'s answer.
     */
    public static Component toggle(NodeRef ref, Optional<Boolean> on) {
        if (SkillTrees.of(ref.skill()).node(ref.id()).isEmpty()) {
            return Component.translatable("skillcraft.tree.unknown", ref.id()).withStyle(ChatFormatting.RED);
        }
        MutableComponent name = nodeName(ref);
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
        return nodeName(tree.ref(id));
    }

    /** A node's or capstone's display name, such as "Rich Veins". */
    public static MutableComponent nodeName(NodeRef ref) {
        return Component.translatable(ref.translationKey());
    }
}
