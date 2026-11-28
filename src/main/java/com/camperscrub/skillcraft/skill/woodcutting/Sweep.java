package com.camperscrub.skillcraft.skill.woodcutting;

/**
 * Sweep numbers. Pure logic: no Minecraft classes.
 *
 * <p>From Woodcutting level 400, chopping a natural log also breaks the nearest connected logs of
 * the tree: 10 at level 400, 10 more at every 100 levels, 70 at level 1000.
 */
public final class Sweep {

    public static final int UNLOCK_LEVEL = 400;

    private Sweep() {
    }

    /**
     * Extra logs each chop breaks at a Woodcutting level.
     *
     * <p>EXERCISE 1. 0 below level 400. From 400: 10 plus 10 for every whole 100 levels past
     * 400. So 400 and 499 → 10, 500 → 20, 950 → 60, 1000 → 70.
     */
    public static int logsAtLevel(int level) {
        if (level < UNLOCK_LEVEL) {
            return 0;
        }
        return 10 * (1 + (level - UNLOCK_LEVEL) / 100);
    }

    /** True if a level-up from {@code oldLevel} to {@code newLevel} crosses level 400. */
    public static boolean unlockedBetween(int oldLevel, int newLevel) {
        return oldLevel < UNLOCK_LEVEL && newLevel >= UNLOCK_LEVEL;
    }

    /** True if a level-up raised the number of logs after Sweep was already unlocked. */
    public static boolean improvedBetween(int oldLevel, int newLevel) {
        return oldLevel >= UNLOCK_LEVEL && logsAtLevel(newLevel) > logsAtLevel(oldLevel);
    }
}