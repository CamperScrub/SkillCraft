package com.camperscrub.skillcraft.skill.excavation;

import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.skill.Skill;

/** Treasure Hunter's chance for one tier. Pure logic: no Minecraft classes. */
public final class TreasureChances {

    private TreasureChances() {
    }

    /** How strong a fading tier is at level 0: 10% of its full chance. */
    public static double startFraction() {
        return Config.get().passives.treasureStartFraction;
    }

    /**
     * How strong the tiers that fade in are at {@code level}, as a share of their full chance:
     * a straight line from {@link #startFraction()} at level 0 to 1 at the max level.
     */
    public static double strength(int level) {
        return startFraction() + (1 - startFraction()) * level / Skill.MAX_LEVEL;
    }

    /**
     * The chance (0 to 1) of finding {@code tier} on one block.
     *
     * <p>Tiers that fade in grow with {@link #strength}, so Uncommon (0.11% full) is 0.011% at
     * level 0, 0.0605% at 500 and 0.11% at 1000. Common stays at its full chance. Treasure Find
     * then multiplies the result: each 100 adds +100%, so Giga Drill Breaker's +100 doubles every
     * tier.
     */
    public static double chance(TreasureTier tier, int level, double treasureFind) {
        double baseChance = tier.fadesIn() ? tier.fullChance() * strength(level) : tier.fullChance();
        return baseChance * (1 + treasureFind / 100);
    }
}
