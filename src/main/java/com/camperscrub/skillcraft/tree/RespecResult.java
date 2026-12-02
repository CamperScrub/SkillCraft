package com.camperscrub.skillcraft.tree;

/** What happened when a player asked to reset one skill's tree. */
public enum RespecResult {
    OK,
    /** Nothing in that tree was bought, so there's nothing to refund (and no levels are taken). */
    NOTHING_TO_REFUND,
    /** Fewer than {@link TreeRules#RESPEC_LEVEL_COST} vanilla levels, and not in creative. */
    NOT_ENOUGH_LEVELS;

    public boolean ok() {
        return this == OK;
    }
}
