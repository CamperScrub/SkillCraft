package com.camperscrub.skillcraft.skill.excavation;

import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.config.SkillCraftConfig;
import com.camperscrub.skillcraft.proc.ChanceSource;
import com.camperscrub.skillcraft.skill.LevelSteps;

import java.util.Optional;

/**
 * Refined Finds numbers. Pure logic: no Minecraft classes.
 *
 * <p>From Excavation level 400, every treasure find has a chance of a second item from the same
 * tier and ground, and that second item has a chance to be upgraded one tier. Both chances step
 * up every 100 levels and stay flat between steps:
 * <pre>
 *   level          400  500  600  700  800  900  1000
 *   second find    20%  25%  30%  35%  40%  45%  50%
 *   upgrade        10%  12.5% 15% 17.5% 20% 22.5% 25%
 * </pre>
 * Treasure Find never changes these, only the first find's chance.
 */
public final class RefinedFinds {

    public static final LevelSteps STEPS = LevelSteps.PASSIVE;
    public static final int UNLOCK_LEVEL = STEPS.unlockLevel();

    private RefinedFinds() {
    }

    /** The second find chance (0 to 1): 0 below level 400, then 20% plus 5% per whole 100 levels. */
    public static double secondFindChance(int level) {
        SkillCraftConfig.Passives passives = Config.get().passives;
        return STEPS.valueAt(level, passives.refinedSecondFindBase, passives.refinedSecondFindPerStep);
    }

    /** The upgrade chance (0 to 1): 0 below level 400, then 10% plus 2.5% per whole 100 levels. */
    public static double upgradeChance(int level) {
        SkillCraftConfig.Passives passives = Config.get().passives;
        return STEPS.valueAt(level, passives.refinedUpgradeBase, passives.refinedUpgradePerStep);
    }

    /**
     * Rolls Refined Finds after a {@code first} find: the tier of the second item, or empty if
     * there isn't one. The upgrade is only rolled when there is a second find. Below level 400 the
     * chance is 0, so nothing ever hits.
     */
    public static Optional<TreasureTier> secondFind(TreasureTier first, int level, ChanceSource random) {
        return secondFind(first, secondFindChance(level), upgradeChance(level), random);
    }

    /**
     * Rolls Refined Finds with chances already worked out (tree nodes such as Keen Eye and Buried
     * Riches change the second find chance). The upgrade is only rolled when there is a second find.
     */
    public static Optional<TreasureTier> secondFind(TreasureTier first, double secondFindChance, double upgradeChance,
                                                    ChanceSource random) {
        if (random.nextDouble() >= secondFindChance) {
            return Optional.empty();
        }
        boolean upgraded = random.nextDouble() < upgradeChance;
        return Optional.of(upgraded ? first.next() : first);
    }

    public static boolean unlockedBetween(int oldLevel, int newLevel) {
        return STEPS.unlockedBetween(oldLevel, newLevel);
    }

    /** True if a level-up raised the chances after Refined Finds was already unlocked. */
    public static boolean improvedBetween(int oldLevel, int newLevel) {
        return STEPS.improvedBetween(oldLevel, newLevel, RefinedFinds::secondFindChance);
    }
}
