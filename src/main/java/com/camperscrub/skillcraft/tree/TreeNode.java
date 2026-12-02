package com.camperscrub.skillcraft.tree;

import java.util.Optional;

/**
 * One node in a skill tree, bought with that skill's points. Pure logic: no Minecraft classes.
 *
 * @param id          stable id, unique within its tree, such as "rich_veins". Never rename one after
 *                    release: saves store ranks by id, and a node that disappears is simply refunded.
 * @param branch      the branch it sits in, such as "prospector"
 * @param minLevel    the skill level needed to buy its first rank
 * @param maxRank     how many ranks it has (1 for a yes/no node)
 * @param costPerRank points per rank; every rank costs the same
 * @param parent      the node that must be owned first (the one above it in its branch), if any
 * @param excludes    the other side of an either/or pair, if this node is one: owning either
 *                    side locks the other until a respec
 * @param switchable  true for a perk the player can turn off and on again (Replanter, Sawmill, Glassblower)
 */
public record TreeNode(String id, String branch, int minLevel, int maxRank, int costPerRank,
                       Optional<String> parent, Optional<String> excludes, boolean switchable) {

    public TreeNode {
        if (maxRank < 1) throw new IllegalArgumentException("A node needs at least one rank: " + id);
        if (costPerRank < 1) throw new IllegalArgumentException("A rank must cost at least 1 point: " + id);
    }

    /** Points to buy every rank. */
    public int totalCost() {
        return maxRank * costPerRank;
    }
}
