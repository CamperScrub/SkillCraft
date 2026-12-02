package com.camperscrub.skillcraft.tree;

import com.camperscrub.skillcraft.config.Config;

import java.util.Map;
import java.util.Optional;

/**
 * The rules for spending points in a tree (design doc: Overview, "Node rules"). Pure logic: it
 * works on a node id → rank map, so the server, the client screen and tests all share it.
 */
public final class TreeRules {

    /** A respec costs this many vanilla levels' worth of experience points (free in creative). */
    public static int respecLevelsWorth() {
        return Config.get().general.respecLevelsWorth;
    }

    /** What a respec costs in vanilla experience points: 30 levels' worth from zero, 1,395. */
    public static long respecXpCost() {
        return VanillaXp.totalForLevel(respecLevelsWorth());
    }

    private final SkillPointRules pointRules;

    public TreeRules(SkillPointRules pointRules) {
        this.pointRules = pointRules;
    }

    /**
     * Points spent in {@code tree}. Ranks of nodes the tree no longer has are ignored, and ranks
     * above a node's max count as the max, so a renamed or shrunk node is refunded automatically.
     */
    public int pointsSpent(SkillTree tree, Map<String, Integer> ranks) {
        int spent = 0;
        for (Map.Entry<String, Integer> entry : ranks.entrySet()) {
            Optional<TreeNode> node = tree.node(entry.getKey());
            if (node.isPresent()) {
                spent += Math.min(entry.getValue(), node.get().maxRank()) * node.get().costPerRank();
            }
        }
        return spent;
    }

    /**
     * Unspent points at {@code level}. Can go below 0 if an admin lowers the level after points
     * were spent; nothing is taken away, the player just can't buy more until they catch up.
     */
    public int pointsAvailable(SkillTree tree, Map<String, Integer> ranks, int level) {
        return pointRules.pointsAt(level) - pointsSpent(tree, ranks);
    }

    /** Whether the next rank of {@code nodeId} can be bought, checking the rules in a fixed order. */
    public BuyResult check(SkillTree tree, Map<String, Integer> ranks, int level, String nodeId) {
        Optional<TreeNode> found = tree.node(nodeId);
        if (found.isEmpty()) {
            return BuyResult.UNKNOWN_NODE;
        }
        TreeNode node = found.get();
        if (rank(ranks, nodeId) >= node.maxRank()) {
            return BuyResult.MAX_RANK;
        }
        if (level < node.minLevel()) {
            return BuyResult.LEVEL_TOO_LOW;
        }
        if (node.parent().isPresent() && !owned(tree, ranks, node.parent().get())) {
            return BuyResult.NEEDS_PARENT;
        }
        if (node.excludes().isPresent() && rank(ranks, node.excludes().get()) > 0) {
            return BuyResult.LOCKED_BY_CHOICE;
        }
        if (pointsAvailable(tree, ranks, level) < node.costPerRank()) {
            return BuyResult.NOT_ENOUGH_POINTS;
        }
        return BuyResult.OK;
    }

    /**
     * True if at least one rank of {@code nodeId} is owned. For one side of an either/or pair,
     * owning the other side counts too, so a node below a choice is reachable either way.
     */
    public boolean owned(SkillTree tree, Map<String, Integer> ranks, String nodeId) {
        if (rank(ranks, nodeId) > 0) {
            return true;
        }
        return tree.node(nodeId)
                .flatMap(TreeNode::excludes)
                .map(other -> rank(ranks, other) > 0)
                .orElse(false);
    }

    private static int rank(Map<String, Integer> ranks, String nodeId) {
        return ranks.getOrDefault(nodeId, 0);
    }
}
