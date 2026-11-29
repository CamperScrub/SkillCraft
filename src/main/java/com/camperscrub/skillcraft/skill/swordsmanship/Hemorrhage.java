package com.camperscrub.skillcraft.skill.swordsmanship;

import com.camperscrub.skillcraft.ability.AbilityTimings;

/**
 * Hemorrhage, Serrated Strikes' growing effect. Pure logic: no Minecraft classes.
 *
 * <p>Everything improves every 50 levels ({@link AbilityTimings#steps}: 1 at level 50, 20 at 1000):
 * <pre>
 *   level                 50     250     500    750     1000
 *   max bleed stacks      1      1       2      2       3
 *   bonus bleed damage    +2.5%  +12.5%  +25%   +37.5%  +50%
 *   heals you for         1.25%  6.25%   12.5%  18.75%  25%   of your bleed damage
 *   spreads on kill to    1      2       3      4       5     enemies
 * </pre>
 */
public final class Hemorrhage {

    private Hemorrhage() {
    }

    /**
     * How many bleeds one target can carry: 1 below level 500, 2 from 500, 3 at 1000. Never less
     * than 1, even at level 0: passive Rupture needs room for its one bleed.
     */
    public static int maxStacks(int level) {
        return 1 + (level / 500);
    }

    /** Extra bleed damage (0 to 1): 2.5% per step. */
    public static double bonusDamage(int level) {
        return 0.025 * AbilityTimings.steps(level);
    }

    /** The share (0 to 1) of bleed damage that heals the player: 1.25% per step. */
    public static double healShare(int level) {
        return 0.0125 * AbilityTimings.steps(level);
    }

    /**
     * How many nearby enemies a dying mob's bleed spreads to: 0 below level 50, then 1 plus 1 for
     * every whole 250 levels. So 50 → 1, 249 → 1, 250 → 2, 1000 → 5.
     */
    public static int spreadTargets(int level) {
        if (level < AbilityTimings.UNLOCK_LEVEL) {
            return 0;
        }
        return 1 + (level / 250);
    }
}