package com.camperscrub.skillcraft.skill.swordsmanship;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RuptureTest {

    private static final double DELTA = 1e-9;

    @Test
    void chanceGrowsFrom10To50Percent() {
        assertEquals(0.10, Rupture.chance(0), DELTA);
        assertEquals(0.20, Rupture.chance(250), DELTA);
        assertEquals(0.30, Rupture.chance(500), DELTA);
        assertEquals(0.50, Rupture.chance(1000), DELTA);
    }

    @Test
    void chanceGrowsEveryLevelNotInSteps() {
        assertEquals(0.1004, Rupture.chance(1), DELTA);
        assertEquals(0.1396, Rupture.chance(99), DELTA);
    }

    @Test
    void mobDamageGrowsFromHalfToOnePerTick() {
        assertEquals(0.5, Rupture.mobTickDamage(0), DELTA);
        assertEquals(0.625, Rupture.mobTickDamage(250), DELTA);
        assertEquals(0.875, Rupture.mobTickDamage(750), DELTA);
        assertEquals(1.0, Rupture.mobTickDamage(1000), DELTA);
    }

    @Test
    void playerDamageStaysLow() {
        assertEquals(0.1, Rupture.playerTickDamage(0), DELTA);
        assertEquals(0.15, Rupture.playerTickDamage(250), DELTA);
        assertEquals(0.3, Rupture.playerTickDamage(1000), DELTA);
    }

    @Test
    void aFullBleedTicksTenTimes() {
        assertEquals(10, Rupture.DURATION_TICKS / Rupture.TICK_INTERVAL);
        assertEquals(10.0, Rupture.mobTickDamage(1000) * Rupture.DURATION_TICKS / Rupture.TICK_INTERVAL, DELTA,
                "10 total bleed damage vs mobs at level 1000");
    }
}
