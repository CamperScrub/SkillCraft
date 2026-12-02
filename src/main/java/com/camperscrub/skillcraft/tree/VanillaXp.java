package com.camperscrub.skillcraft.tree;

/**
 * Vanilla's experience maths (the green XP bar, not skill XP). Pure logic: no Minecraft classes.
 * Levels get more expensive as they go up, so "30 levels' worth" is a fixed number of points
 * (1,395), whatever level the player is at.
 */
public final class VanillaXp {

    private VanillaXp() {
    }

    /** Points needed to go from {@code level} to the next one, as vanilla works it out. */
    public static int toNextLevel(int level) {
        if (level >= 30) {
            return 112 + (level - 30) * 9;
        }
        if (level >= 15) {
            return 37 + (level - 15) * 5;
        }
        return 7 + level * 2;
    }

    /** Points it takes to get from level 0 to {@code level}. */
    public static long totalForLevel(int level) {
        long total = 0;
        for (int l = 0; l < level; l++) {
            total += toNextLevel(l);
        }
        return total;
    }

    /** A player's points in total, from their level and how far along the bar they are (0 to 1). */
    public static long total(int level, float progress) {
        return totalForLevel(level) + Math.round(progress * toNextLevel(level));
    }
}
