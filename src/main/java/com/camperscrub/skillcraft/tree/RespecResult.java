package com.camperscrub.skillcraft.tree;

/** What happened when a player asked to reset one skill's tree. */
public enum RespecResult {
    OK,
    /** Nothing in that tree was bought, so there's nothing to refund (and no levels are taken). */
    NOTHING_TO_REFUND,
    /** Fewer than {@link TreeRules#respecXpCost()} vanilla experience points, and not in creative. */
    NOT_ENOUGH_XP;

    public boolean ok() {
        return this == OK;
    }
}
