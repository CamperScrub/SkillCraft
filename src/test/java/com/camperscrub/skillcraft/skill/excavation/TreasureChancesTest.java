package com.camperscrub.skillcraft.skill.excavation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TreasureChancesTest {

    private static final double DELTA = 1e-12;

    @Test
    void commonIsTheSameAtEveryLevel() {
        assertEquals(0.0045, TreasureChances.chance(TreasureTier.COMMON, 0, 0), DELTA);
        assertEquals(0.0045, TreasureChances.chance(TreasureTier.COMMON, 1000, 0), DELTA);
    }

    @Test
    void higherTiersStartAtATenth() {
        assertEquals(0.00011, TreasureChances.chance(TreasureTier.UNCOMMON, 0, 0), DELTA);
        assertEquals(0.000003, TreasureChances.chance(TreasureTier.LEGENDARY, 0, 0), DELTA);
    }

    @Test
    void higherTiersAreHalfwayGrownAtLevel500() {
        // 55% of full strength: Uncommon 0.0605%, Rare 0.0165%, Epic 0.00495%, Legendary 0.00165%
        assertEquals(0.000605, TreasureChances.chance(TreasureTier.UNCOMMON, 500, 0), DELTA);
        assertEquals(0.000165, TreasureChances.chance(TreasureTier.RARE, 500, 0), DELTA);
        assertEquals(0.0000495, TreasureChances.chance(TreasureTier.EPIC, 500, 0), DELTA);
        assertEquals(0.0000165, TreasureChances.chance(TreasureTier.LEGENDARY, 500, 0), DELTA);
    }

    @Test
    void higherTiersReachFullStrengthAtMaxLevel() {
        assertEquals(0.0011, TreasureChances.chance(TreasureTier.UNCOMMON, 1000, 0), DELTA);
        assertEquals(0.00003, TreasureChances.chance(TreasureTier.LEGENDARY, 1000, 0), DELTA);
    }

    @Test
    void hundredTreasureFindDoublesEveryTier() {
        assertEquals(0.009, TreasureChances.chance(TreasureTier.COMMON, 1000, 100), DELTA);
        assertEquals(0.00121, TreasureChances.chance(TreasureTier.UNCOMMON, 500, 100), DELTA);
    }

    @Test
    void mythicIsNeverRolledDirectly() {
        assertEquals(0, TreasureChances.chance(TreasureTier.MYTHIC, 1000, 100), DELTA);
    }
}
