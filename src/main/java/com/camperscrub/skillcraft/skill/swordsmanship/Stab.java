package com.camperscrub.skillcraft.skill.swordsmanship;

import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.config.SkillCraftConfig;
import com.camperscrub.skillcraft.skill.LevelSteps;

/**
 * Stab numbers. Pure logic: no Minecraft classes.
 *
 * <p>From Swordsmanship level 400, every sword hit deals bonus damage that ignores armour, so it
 * shines against heavily armoured mobs. +1 at level 400, then +0.5 every 100 levels:
 * <pre>
 *   level        400  500  600  700  800  900  1000
 *   vs mobs      +1   +1.5 +2   +2.5 +3   +3.5 +4
 *   vs players   75% of that: +0.75 at 400 up to +3 at 1000
 * </pre>
 */
public final class Stab {

    public static final LevelSteps STEPS = LevelSteps.PASSIVE;
    public static final int UNLOCK_LEVEL = STEPS.unlockLevel();

    /** Players take three quarters of the bonus, to keep PvP fair. */
    public static double playerFactor() {
        return Config.get().passives.stabPlayerFactor;
    }

    private Stab() {
    }

    /** The bonus against mobs: 0 below level 400, then 1 plus 0.5 for every whole 100 levels past 400. */
    public static double bonusDamage(int level) {
        SkillCraftConfig.Passives passives = Config.get().passives;
        return STEPS.valueAt(level, passives.stabBase, passives.stabPerStep);
    }

    /** The bonus against players: {@link #bonusDamage} scaled by {@link #playerFactor()}. */
    public static double bonusAgainstPlayers(int level) {
        return bonusDamage(level) * playerFactor();
    }

    public static boolean unlockedBetween(int oldLevel, int newLevel) {
        return STEPS.unlockedBetween(oldLevel, newLevel);
    }

    /** True if a level-up raised the bonus after Stab was already unlocked. */
    public static boolean improvedBetween(int oldLevel, int newLevel) {
        return STEPS.improvedBetween(oldLevel, newLevel, Stab::bonusDamage);
    }
}
