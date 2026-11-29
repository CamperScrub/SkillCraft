package com.camperscrub.skillcraft.skill.excavation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TreasureStyleTest {

    private static final float DELTA = 1e-3f;

    @Test
    void commonFindsRingTheLowestNote() {
        assertEquals(0.7f, TreasureStyle.pitch(TreasureTier.COMMON), DELTA);
    }

    @Test
    void eachTierRingsAMajorThirdHigher() {
        // Four semitones up multiplies the pitch by 2^(4/12), about 1.26
        assertEquals(0.882f, TreasureStyle.pitch(TreasureTier.UNCOMMON), DELTA);
        assertEquals(1.111f, TreasureStyle.pitch(TreasureTier.RARE), DELTA);
        assertEquals(1.4f, TreasureStyle.pitch(TreasureTier.EPIC), DELTA, "three thirds make an octave: double");
        assertEquals(1.764f, TreasureStyle.pitch(TreasureTier.LEGENDARY), DELTA);
    }

    @Test
    void neverAboveMinecraftsHighestPitch() {
        assertEquals(2.0f, TreasureStyle.pitch(TreasureTier.MYTHIC), DELTA, "2.22 would be capped by the game anyway");
    }

    @Test
    void rarerTiersSparkleMore() {
        assertEquals(6, TreasureStyle.sparkles(TreasureTier.COMMON));
        assertEquals(18, TreasureStyle.sparkles(TreasureTier.RARE));
        assertEquals(36, TreasureStyle.sparkles(TreasureTier.MYTHIC));
    }

    @Test
    void everyTierHasItsOwnColour() {
        long distinct = java.util.Arrays.stream(TreasureTier.values()).map(TreasureStyle::colour).distinct().count();
        assertEquals(TreasureTier.values().length, (int) distinct);
    }
}
