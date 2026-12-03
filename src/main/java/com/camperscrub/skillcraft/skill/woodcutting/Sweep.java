package com.camperscrub.skillcraft.skill.woodcutting;

import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.config.SkillCraftConfig;
import com.camperscrub.skillcraft.skill.LevelSteps;

/**
 * Sweep numbers. Pure logic: no Minecraft classes.
 *
 * <p>From Woodcutting level 400, chopping a natural log also breaks the nearest connected logs of
 * the tree: 10 at level 400, 10 more at every 100 levels, 70 at level 1000.
 */
public final class Sweep {

    public static final LevelSteps STEPS = LevelSteps.PASSIVE;
    public static final int UNLOCK_LEVEL = STEPS.unlockLevel();

    private Sweep() {
    }

    /**
     * Extra logs each chop breaks at a Woodcutting level: 0 below 400, then 10 plus 10 for every
     * whole 100 levels past 400. So 400 and 499 → 10, 500 → 20, 950 → 60, 1000 → 70.
     */
    public static int logsAtLevel(int level) {
        SkillCraftConfig.Passives passives = Config.get().passives;
        return STEPS.valueAt(level, passives.sweepBaseLogs, passives.sweepLogsPerStep);
    }

    /** True if a level-up from {@code oldLevel} to {@code newLevel} crosses level 400. */
    public static boolean unlockedBetween(int oldLevel, int newLevel) {
        return STEPS.unlockedBetween(oldLevel, newLevel);
    }

    /** True if a level-up raised the number of logs after Sweep was already unlocked. */
    public static boolean improvedBetween(int oldLevel, int newLevel) {
        return STEPS.improvedBetween(oldLevel, newLevel, Sweep::logsAtLevel);
    }
}
