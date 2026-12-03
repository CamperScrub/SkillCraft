package com.camperscrub.skillcraft.tree;

/**
 * What a respec did: whether it happened, and how many points it refunded (the points that were
 * spent in the tree, 0 if it didn't happen).
 */
public record RespecOutcome(RespecResult result, int refunded) {

    public boolean ok() {
        return result.ok();
    }
}
