package com.camperscrub.skillcraft.skill.excavation;

import com.camperscrub.skillcraft.config.Config;
/** Treasure Hunter's chance for one tier. Pure logic: no Minecraft classes. */
public final class TreasureChances {

    public static final int MAX_LEVEL = 1000;

    /** How strong a fading tier is at level 0: 10% of its full chance. */
    public static double startFraction() {
        return Config.get().passives.treasureStartFraction;
    }

    private TreasureChances() {
    }

    /**
     * The chance (0 to 1) of finding {@code tier} on one block.
     *
     * <p>Tiers that fade in grow in a straight line from 10% of their full chance at level 0 to
     * full at level 1000, so Uncommon (0.11% full) is 0.011% at level 0, 0.0605% at 500 and 0.11% at
     * 1000.
     * Common stays at its full chance. Treasure Find then multiplies the result: each 100 adds
     * +100%, so Giga Drill Breaker's +100 doubles every tier.
     */
    public static double chance(TreasureTier tier, int level, double treasureFind) {
        double baseChance;
        if (tier.fadesIn()) {
            baseChance = tier.fullChance() * (startFraction() + (1 - startFraction()) * level / 1000.0);
        } else {
            baseChance = tier.fullChance();
        }
        return baseChance * (1 + treasureFind / 100);
    }
}