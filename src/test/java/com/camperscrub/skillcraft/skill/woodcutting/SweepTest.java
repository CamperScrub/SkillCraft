package com.camperscrub.skillcraft.skill.woodcutting;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SweepTest {

    @Test
    void nothingBeforeLevel400() {
        assertEquals(0, Sweep.logsAtLevel(0));
        assertEquals(0, Sweep.logsAtLevel(399));
    }

    @Test
    void tenLogsAtLevel400() {
        assertEquals(10, Sweep.logsAtLevel(400));
        assertEquals(10, Sweep.logsAtLevel(499));
    }

    @Test
    void tenMoreEveryHundredLevels() {
        assertEquals(20, Sweep.logsAtLevel(500));
        assertEquals(40, Sweep.logsAtLevel(700));
        assertEquals(60, Sweep.logsAtLevel(950));
    }

    @Test
    void seventyAtMaxLevel() {
        assertEquals(70, Sweep.logsAtLevel(1000));
    }

    @Test
    void unlocksAt400AndImprovesEachStepAfter() {
        assertTrue(Sweep.unlockedBetween(399, 400));
        assertFalse(Sweep.improvedBetween(399, 400));
        assertTrue(Sweep.improvedBetween(499, 500));
        assertFalse(Sweep.improvedBetween(500, 599));
    }
}
