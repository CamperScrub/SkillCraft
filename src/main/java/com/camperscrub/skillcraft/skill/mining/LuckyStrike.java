package com.camperscrub.skillcraft.skill.mining;

import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.config.SkillCraftConfig;
import com.camperscrub.skillcraft.skill.LevelSteps;

/**
 * Lucky Strike numbers. Pure logic: no Minecraft classes.
 *
 * <p>From Mining level 400, natural stone, deepslate and netherrack have a chance to drop one
 * bonus item. The chance is 1% at level 400 and jumps by 0.5% at every 100 levels, reaching 4%
 * at level 1000. It stays flat between jumps.
 */
public final class LuckyStrike {

    public static final LevelSteps STEPS = LevelSteps.PASSIVE;
    public static final int UNLOCK_LEVEL = STEPS.unlockLevel();

    private LuckyStrike() {
    }

    /**
     * The chance (0 to 1) at a Mining level: 0 below 400, then 1% plus 0.5% for every whole 100
     * levels past 400. So 400 and 499 → 1%, 500 → 1.5%, 950 → 3.5%, 1000 → 4%.
     */
    public static double chanceAtLevel(int level) {
        SkillCraftConfig.Passives passives = Config.get().passives;
        return STEPS.valueAt(level, passives.luckyStrikeBase, passives.luckyStrikePerStep);
    }

    public static boolean unlockedBetween(int oldLevel, int newLevel) {
        return STEPS.unlockedBetween(oldLevel, newLevel);
    }

    /** True if a level-up from {@code oldLevel} to {@code newLevel} raised the chance after it was already unlocked. */
    public static boolean improvedBetween(int oldLevel, int newLevel) {
        return STEPS.improvedBetween(oldLevel, newLevel, LuckyStrike::chanceAtLevel);
    }
}
