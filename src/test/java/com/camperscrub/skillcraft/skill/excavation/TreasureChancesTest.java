package com.camperscrub.skillcraft.skill.excavation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TreasureChancesTest {

    private static final double DELTA = 1e-12;

    @Test
    void commonIsTheSameAtEveryLevel() {
        assertEquals(0.04, TreasureChances.chance(TreasureTier.COMMON, 0, 0), DELTA);
        assertEquals(0.04, TreasureChances.chance(TreasureTier.COMMON, 1000, 0), DELTA);
    }

    @Test
    void higherTiersStartAtATenth() {
        assertEquals(0.003, TreasureChances.chance(TreasureTier.UNCOMMON, 0, 0), DELTA);
        assertEquals(0.0001, TreasureChances.chance(TreasureTier.LEGENDARY, 0, 0), DELTA);
    }

    @Test
    void higherTiersAreHalfwayGrownAtLevel500() {
        // The doc's table: Uncommon 1.65%, Rare 0.55%, Epic 0.22%, Legendary 0.055%
        assertEquals(0.0165, TreasureChances.chance(TreasureTier.UNCOMMON, 500, 0), DELTA);
        assertEquals(0.0055, TreasureChances.chance(TreasureTier.RARE, 500, 0), DELTA);
        assertEquals(0.0022, TreasureChances.chance(TreasureTier.EPIC, 500, 0), DELTA);
        assertEquals(0.00055, TreasureChances.chance(TreasureTier.LEGENDARY, 500, 0), DELTA);
    }

    @Test
    void higherTiersReachFullStrengthAtMaxLevel() {
        assertEquals(0.03, TreasureChances.chance(TreasureTier.UNCOMMON, 1000, 0), DELTA);
        assertEquals(0.001, TreasureChances.chance(TreasureTier.LEGENDARY, 1000, 0), DELTA);
    }

    @Test
    void hundredTreasureFindDoublesEveryTier() {
        assertEquals(0.08, TreasureChances.chance(TreasureTier.COMMON, 1000, 100), DELTA);
        assertEquals(0.033, TreasureChances.chance(TreasureTier.UNCOMMON, 500, 100), DELTA);
    }

    @Test
    void mythicIsNeverRolledDirectly() {
        assertEquals(0, TreasureChances.chance(TreasureTier.MYTHIC, 1000, 100), DELTA);
    }
}
