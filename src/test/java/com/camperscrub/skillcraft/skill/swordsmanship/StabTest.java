package com.camperscrub.skillcraft.skill.swordsmanship;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StabTest {

    private static final double DELTA = 1e-9;

    @Test
    void nothingBeforeLevel400() {
        assertEquals(0, Stab.bonusDamage(0), DELTA);
        assertEquals(0, Stab.bonusDamage(399), DELTA);
        assertEquals(0, Stab.bonusAgainstPlayers(399), DELTA);
    }

    @Test
    void startsAtOneAtLevel400AndStaysFlatUntil500() {
        assertEquals(1.0, Stab.bonusDamage(400), DELTA);
        assertEquals(1.0, Stab.bonusDamage(499), DELTA);
    }

    @Test
    void addsHalfADamageEvery100Levels() {
        assertEquals(1.5, Stab.bonusDamage(500), DELTA);
        assertEquals(3.5, Stab.bonusDamage(950), DELTA);
        assertEquals(4.0, Stab.bonusDamage(1000), DELTA);
    }

    @Test
    void playersTakeThreeQuarters() {
        assertEquals(0.75, Stab.bonusAgainstPlayers(400), DELTA);
        assertEquals(2.25, Stab.bonusAgainstPlayers(800), DELTA);
        assertEquals(3.0, Stab.bonusAgainstPlayers(1000), DELTA);
    }

    @Test
    void unlocksAtLevel400() {
        assertTrue(Stab.unlockedBetween(399, 400));
        assertTrue(Stab.unlockedBetween(350, 450));
        assertFalse(Stab.unlockedBetween(400, 401));
        assertFalse(Stab.unlockedBetween(100, 399));
    }

    @Test
    void improvesAtEachStepAfterUnlocking() {
        assertTrue(Stab.improvedBetween(499, 500));
        assertTrue(Stab.improvedBetween(999, 1000));
        assertFalse(Stab.improvedBetween(399, 400), "that's the unlock, not an improvement");
        assertFalse(Stab.improvedBetween(500, 599));
    }
}
