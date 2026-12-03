package com.camperscrub.skillcraft.ability;

import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.skill.LevelSteps;
import com.camperscrub.skillcraft.util.Ticks;

/**
 * Numbers shared by every super ability. Pure logic: no Minecraft classes.
 *
 * <p>Abilities unlock at level 50. They last 5 seconds at level 50 plus 1 second every 50 levels
 * after that (24 seconds at level 1000), and their growing effect steps up at the same times.
 */
public final class AbilityTimings {

    public static final int UNLOCK_LEVEL = 50;
    /** Unlocks at 50 and steps up every 50 levels after that. */
    private static final LevelSteps STEPS = new LevelSteps(UNLOCK_LEVEL, 50);

    private AbilityTimings() {
    }

    public static int readiedSeconds() {
        return Config.get().abilities.readiedSeconds;
    }

    public static int cooldownSeconds() {
        return Config.get().abilities.cooldownSeconds;
    }

    /** How long a readied ability waits for the first block or hit, in ticks. */
    public static long readiedTicks() {
        return Ticks.ofSeconds(readiedSeconds());
    }

    /** The cooldown everyone has before skill tree nodes shorten it, in ticks. */
    public static long baseCooldownTicks() {
        return Ticks.ofSeconds(cooldownSeconds());
    }

    /**
     * How long the ability lasts, in seconds: 0 below level 50, then 5 plus 1 for every whole 50
     * levels past 50. So 50 and 99 → 5, 100 → 6, 500 → 14, 1000 → 24.
     */
    public static int durationSeconds(int level) {
        return STEPS.valueAt(level, 5, 1);
    }

    /** {@link #durationSeconds} in ticks. */
    public static long durationTicks(int level) {
        return Ticks.ofSeconds(durationSeconds(level));
    }

    /**
     * How many times the growing effect has stepped up: 1 at level 50, 2 at 100 … 20 at 1000.
     * 0 below level 50. Gathering abilities give +5 Yield per step, so Super Breaker's bonus is
     * +5 at level 50, +50 at 500 and +100 at 1000.
     */
    public static int steps(int level) {
        return STEPS.valueAt(level, 1, 1);
    }

    /** True if a level-up from {@code oldLevel} to {@code newLevel} crosses level 50. */
    public static boolean unlockedBetween(int oldLevel, int newLevel) {
        return STEPS.unlockedBetween(oldLevel, newLevel);
    }

    /** True if a level-up from {@code oldLevel} to {@code newLevel} stepped the growing effect up after it was already unlocked. */
    public static boolean improvedBetween(int oldLevel, int newLevel) {
        return STEPS.improvedBetween(oldLevel, newLevel, AbilityTimings::steps);
    }
}
