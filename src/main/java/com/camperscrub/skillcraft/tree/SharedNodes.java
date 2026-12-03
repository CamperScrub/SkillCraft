package com.camperscrub.skillcraft.tree;

/**
 * Node ids every skill's tree has, with the same meaning in each: Quick Recovery shortens the
 * super ability's cooldown and Mastery, the level 1000 capstone, halves it. Each skill's own
 * "Extended …" node is in its {@code *Nodes} class.
 */
public final class SharedNodes {

    public static final String QUICK_RECOVERY = "quick_recovery";
    public static final String MASTERY = "mastery";

    private SharedNodes() {
    }
}
