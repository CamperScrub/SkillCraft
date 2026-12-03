package com.camperscrub.skillcraft.skill;

import java.util.function.IntToDoubleFunction;

/**
 * Something that unlocks at a skill level and then improves in steps every so many levels, staying
 * flat in between. Pure logic: no Minecraft classes.
 *
 * <p>Lucky Strike, Sweep, Refined Finds and Stab all unlock at 400 and step every 100
 * ({@link #PASSIVE}); super abilities unlock at 50 and step every 50.
 *
 * @param unlockLevel the first level it works at
 * @param every       levels between steps
 */
public record LevelSteps(int unlockLevel, int every) {

    /** The level 400 passives: unlock at 400, step up every 100 levels after that. */
    public static final LevelSteps PASSIVE = new LevelSteps(400, 100);

    public LevelSteps {
        if (unlockLevel < 0) throw new IllegalArgumentException("unlockLevel cannot be negative: " + unlockLevel);
        if (every < 1) throw new IllegalArgumentException("every must be at least 1: " + every);
    }

    public boolean isUnlocked(int level) {
        return level >= unlockLevel;
    }

    /** Whole steps past the unlock level: 0 from the unlock until the first step, and 0 while locked. */
    public int stepsPast(int level) {
        return isUnlocked(level) ? (level - unlockLevel) / every : 0;
    }

    /** {@code base} at the unlock level plus {@code perStep} for every step after it; 0 while locked. */
    public double valueAt(int level, double base, double perStep) {
        return isUnlocked(level) ? base + perStep * stepsPast(level) : 0;
    }

    /** {@link #valueAt(int, double, double)} for whole numbers. */
    public int valueAt(int level, int base, int perStep) {
        return isUnlocked(level) ? base + perStep * stepsPast(level) : 0;
    }

    /** True if a level-up from {@code oldLevel} to {@code newLevel} crosses the unlock level. */
    public boolean unlockedBetween(int oldLevel, int newLevel) {
        return !isUnlocked(oldLevel) && isUnlocked(newLevel);
    }

    /**
     * True if a level-up raised {@code value} after it was already unlocked. Compares the values
     * rather than the steps, so a step that a config sets to +0 isn't announced as an improvement.
     */
    public boolean improvedBetween(int oldLevel, int newLevel, IntToDoubleFunction value) {
        return isUnlocked(oldLevel) && value.applyAsDouble(newLevel) > value.applyAsDouble(oldLevel);
    }
}
