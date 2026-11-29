package com.camperscrub.skillcraft.skill.excavation;

/** Treasure Hunter's chance for one tier. Pure logic: no Minecraft classes. */
public final class TreasureChances {

    public static final int MAX_LEVEL = 1000;
    /** How strong a fading tier is at level 0: 10% of its full chance. */
    public static final double START_FRACTION = 0.1;

    private TreasureChances() {
    }

    /**
     * The chance (0 to 1) of finding {@code tier} on one block.
     *
     * <p>EXERCISE 1. Two steps:
     * <ol>
     *   <li>The base chance. Tiers that don't fade in use {@code fullChance()} as it is. Tiers
     *       that do grow in a straight line from {@code START_FRACTION} of full at level 0 to
     *       full at {@code MAX_LEVEL}: full × (0.1 + 0.9 × level / 1000). So Uncommon (3% full)
     *       is 0.3% at level 0, 1.65% at 500 and 3% at 1000.</li>
     *   <li>Treasure Find: each 100 adds +100%, so multiply by (1 + treasureFind / 100).
     *       Giga Drill Breaker's +100 doubles every tier.</li>
     * </ol>
     * Watch out for integer division: {@code level / 1000} is 0 for every level below 1000.
     */
    public static double chance(TreasureTier tier, int level, double treasureFind) {
        double baseChance;
        if (tier.fadesIn()) {
            baseChance =  tier.fullChance() * (0.1 + 0.9 * level / 1000.0);
        } else {
            baseChance = tier.fullChance();
        }
        return baseChance * (1 + treasureFind / 100);
    }
}