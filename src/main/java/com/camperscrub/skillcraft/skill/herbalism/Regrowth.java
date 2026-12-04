package com.camperscrub.skillcraft.skill.herbalism;

import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.config.SkillCraftConfig;
import com.camperscrub.skillcraft.skill.LevelSteps;
import com.camperscrub.skillcraft.yield.Yield;


/**
 * Regrowth numbers. Pure logic: no Minecraft classes.
 *
 * <p>From Herbalism level 400, a crop that Reap replants can come back part-grown: 25% at 400,
 * 25% more at every 100 levels, 175% at 1000. It works like Yield: each whole 100% is a growth
 * stage for certain, and the rest is the chance of one more.
 */
public final class Regrowth {

    public static final LevelSteps STEPS = LevelSteps.PASSIVE;
    public static final int UNLOCK_LEVEL = STEPS.unlockLevel();

    private Regrowth() {
    }

    /** Regrowth at a level as a fraction (0.25 is 25%): 0 below 400, 0.25 at 400, 1.75 at 1000. */
    public static double atLevel(int level) {
        SkillCraftConfig.Passives passives = Config.get().passives;
        return STEPS.valueAt(level, passives.regrowthBase, passives.regrowthPerStep);
    }

    /**
     * The growth stages a replanted crop starts with: the whole hundreds of {@code regrowth}, plus
     * one if {@code roll} (a fresh 0 to 1 number) is under the rest. Never reaches {@code lastStage},
     * so a replanted crop is never fully grown.
     */
    public static int stages(double regrowth, double roll, int lastStage) {
        double percent = regrowth * 100;
        int stages = Yield.guaranteedCopies(percent) + (roll < Yield.leftoverChance(percent) ? 1 : 0);
        return Math.max(0, Math.min(stages, lastStage - 1));
    }

    public static boolean unlockedBetween(int oldLevel, int newLevel) {
        return STEPS.unlockedBetween(oldLevel, newLevel);
    }

    public static boolean improvedBetween(int oldLevel, int newLevel) {
        return STEPS.improvedBetween(oldLevel, newLevel, Regrowth::atLevel);
    }
}
