package com.camperscrub.skillcraft.ability;

import com.camperscrub.skillcraft.config.Config;
/**
 * Numbers shared by every super ability. Pure logic: no Minecraft classes.
 *
 * <p>Abilities unlock at level 50. They last 5 seconds at level 50 plus 1 second every 50 levels
 * after that (24 seconds at level 1000), and their growing effect steps up at the same times.
 */
public final class AbilityTimings {

    public static final int UNLOCK_LEVEL = 50;
    public static final int TICKS_PER_SECOND = 20;

    public static int readiedSeconds() {
        return Config.get().abilities.readiedSeconds;
    }

    public static int cooldownSeconds() {
        return Config.get().abilities.cooldownSeconds;
    }

    private AbilityTimings() {
    }

    /**
     * How long the ability lasts, in seconds: 0 below level 50, then 5 plus 1 for every whole 50
     * levels past 50. So 50 and 99 → 5, 100 → 6, 500 → 14, 1000 → 24.
     */
    public static int durationSeconds(int level) {
        if (level < UNLOCK_LEVEL) {
            return 0;
        }
        return 4 + (level / 50);
    }

    /**
     * How many times the growing effect has stepped up: 1 at level 50, 2 at 100 … 20 at 1000.
     * 0 below level 50. Gathering abilities give +5 Yield per step, so Super Breaker's bonus is
     * +5 at level 50, +50 at 500 and +100 at 1000.
     */
    public static int steps(int level) {
        if (level < UNLOCK_LEVEL) {
            return 0;
        }
        return level / 50;
    }

    /** True if a level-up from {@code oldLevel} to {@code newLevel} crosses level 50. */
    public static boolean unlockedBetween(int oldLevel, int newLevel) {
        return oldLevel < UNLOCK_LEVEL && newLevel >= UNLOCK_LEVEL;
    }

    /** "3:12" for 192 seconds. */
    public static String minutesAndSeconds(long seconds) {
        return "%d:%02d".formatted(seconds / 60, seconds % 60);
    }

    /** True if a level-up from {@code oldLevel} to {@code newLevel} stepped the growing effect up after it was already unlocked. */
    public static boolean improvedBetween(int oldLevel, int newLevel) {
        return oldLevel >= UNLOCK_LEVEL && steps(newLevel) > steps(oldLevel);
    }
}