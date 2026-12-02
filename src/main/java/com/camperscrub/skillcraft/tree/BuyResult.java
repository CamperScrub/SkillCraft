package com.camperscrub.skillcraft.tree;

/** Whether a node's next rank can be bought, and if not, the first reason why. */
public enum BuyResult {
    OK,
    /** No node with that id in this skill's tree. */
    UNKNOWN_NODE,
    /** Every rank is already owned. */
    MAX_RANK,
    /** The skill's level is below the node's gate. */
    LEVEL_TOO_LOW,
    /** The node above it in its branch isn't owned yet. */
    NEEDS_PARENT,
    /** The other side of its either/or pair is owned. */
    LOCKED_BY_CHOICE,
    /** Not enough unspent points for one rank. */
    NOT_ENOUGH_POINTS;

    public boolean ok() {
        return this == OK;
    }
}
