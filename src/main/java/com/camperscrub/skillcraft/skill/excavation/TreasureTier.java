package com.camperscrub.skillcraft.skill.excavation;

import java.util.Locale;

/**
 * Treasure Hunter's tiers, with their numbers from the design doc. Each ground has one loot table
 * per tier, at {@code data/skillcraft/loot_table/treasure/<ground>/<tier>.json}. These numbers
 * aren't in the config: the loot tables and tier colours are tuned around them.
 */
public enum TreasureTier {
    //          full chance, fades in, Excavation XP, orb XP
    COMMON(0.0045, false, 10, 2, 3),
    UNCOMMON(0.0011, true, 40, 5, 8),
    RARE(0.0003, true, 150, 10, 15),
    EPIC(0.00009, true, 500, 25, 30),
    LEGENDARY(0.00003, true, 1500, 50, 60),
    /** Never rolled directly: only Refined Finds can upgrade a Legendary into one. */
    MYTHIC(0, true, 5000, 100, 100);

    private final double fullChance;
    private final boolean fadesIn;
    private final int excavationXp;
    private final int minOrbXp;
    private final int maxOrbXp;

    TreasureTier(double fullChance, boolean fadesIn, int excavationXp, int minOrbXp, int maxOrbXp) {
        this.fullChance = fullChance;
        this.fadesIn = fadesIn;
        this.excavationXp = excavationXp;
        this.minOrbXp = minOrbXp;
        this.maxOrbXp = maxOrbXp;
    }

    /** The chance at level 1000, with no Treasure Find. */
    public double fullChance() {
        return fullChance;
    }

    /** True if the chance starts at 10% of full at level 0 and grows to full at level 1000. */
    public boolean fadesIn() {
        return fadesIn;
    }

    public int excavationXp() {
        return excavationXp;
    }

    public int minOrbXp() {
        return minOrbXp;
    }

    public int maxOrbXp() {
        return maxOrbXp;
    }

    /** The tier above this one. Mythic is the top, so it stays Mythic. */
    public TreasureTier next() {
        TreasureTier[] tiers = values();
        return tiers[Math.min(ordinal() + 1, tiers.length - 1)];
    }

    /** "common", "uncommon"…: the loot table's file name. */
    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }
}