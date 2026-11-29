package com.camperscrub.skillcraft.skill.swordsmanship;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HemorrhageTest {

    private static final double DELTA = 1e-9;

    @Test
    void oneStackUntilLevel500ThenTwoThenThreeAtMax() {
        assertEquals(1, Hemorrhage.maxStacks(0), "passive Rupture still needs room for one bleed");
        assertEquals(1, Hemorrhage.maxStacks(499));
        assertEquals(2, Hemorrhage.maxStacks(500));
        assertEquals(2, Hemorrhage.maxStacks(999));
        assertEquals(3, Hemorrhage.maxStacks(1000));
    }

    @Test
    void bleedDamageGrows2Point5PercentEvery50Levels() {
        assertEquals(0, Hemorrhage.bonusDamage(49), DELTA);
        assertEquals(0.025, Hemorrhage.bonusDamage(50), DELTA);
        assertEquals(0.025, Hemorrhage.bonusDamage(99), DELTA);
        assertEquals(0.125, Hemorrhage.bonusDamage(250), DELTA);
        assertEquals(0.25, Hemorrhage.bonusDamage(500), DELTA);
        assertEquals(0.5, Hemorrhage.bonusDamage(1000), DELTA);
    }

    @Test
    void healingIsHalfTheDamageBonus() {
        assertEquals(0, Hemorrhage.healShare(49), DELTA);
        assertEquals(0.0125, Hemorrhage.healShare(50), DELTA);
        assertEquals(0.125, Hemorrhage.healShare(500), DELTA);
        assertEquals(0.25, Hemorrhage.healShare(1000), DELTA);
    }

    @Test
    void spreadsToOneMoreEnemyEvery250Levels() {
        assertEquals(0, Hemorrhage.spreadTargets(49));
        assertEquals(1, Hemorrhage.spreadTargets(50));
        assertEquals(1, Hemorrhage.spreadTargets(249));
        assertEquals(2, Hemorrhage.spreadTargets(250));
        assertEquals(4, Hemorrhage.spreadTargets(750));
        assertEquals(5, Hemorrhage.spreadTargets(1000));
    }

    @Test
    void threeStacksAtMaxDealAbout9DamageASecond() {
        double perTick = Rupture.mobTickDamage(1000) * (1 + Hemorrhage.bonusDamage(1000));
        double perSecond = Hemorrhage.maxStacks(1000) * perTick * 2; // two ticks a second
        assertEquals(9.0, perSecond, DELTA);
        assertEquals(2.25, perSecond * Hemorrhage.healShare(1000), DELTA, "and heal about 2 a second");
    }
}
