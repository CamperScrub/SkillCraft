package com.camperscrub.skillcraft.perk;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class DurabilitySaversTest {

    @Test
    void noChanceKeepsEveryPoint() {
        assertEquals(5, DurabilitySavers.reduce(5, 0, () -> 0.0));
    }

    @Test
    void eachPointIsRolledOnItsOwn() {
        // 45% save chance: rolls under 0.45 are saved, the rest kept.
        double[] rolls = {0.1, 0.5, 0.44, 0.45, 0.9};
        int[] next = {0};
        assertEquals(3, DurabilitySavers.reduce(5, 0.45, () -> rolls[next[0]++]));
    }

    @Test
    void aFullChanceSavesEverything() {
        assertEquals(0, DurabilitySavers.reduce(7, 1.0, () -> 0.999));
    }

    @Test
    void hardenedPicksAtMaxSavesAbout45Percent() {
        Random random = new Random(42);
        int kept = DurabilitySavers.reduce(100_000, 0.45, random::nextDouble);
        assertEquals(55_000, kept, 1_000);
    }
}
