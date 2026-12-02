package com.camperscrub.skillcraft.ability;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AbilityTimerExtensionTest {

    /** Readied at 0 and activated at 10 for 100 ticks, with a 1000-tick cooldown. */
    private static AbilityTimer running() {
        AbilityTimer timer = new AbilityTimer();
        timer.ready(0, 80);
        timer.activate(10, 100, 1000);
        return timer;
    }

    @Test
    void extendingPushesTheEndAndTheCooldownBack() {
        AbilityTimer timer = running();
        assertTrue(timer.extendActive(50, 20));

        assertEquals(AbilityPhase.ACTIVE, timer.phase(120));    // would have ended at 110
        assertEquals(AbilityPhase.COOLDOWN, timer.phase(130));
        assertEquals(1000, timer.ticksLeft(130));               // cooldown is still its full length
    }

    @Test
    void onlyARunningAbilityCanBeExtended() {
        AbilityTimer timer = running();
        assertFalse(timer.extendActive(200, 20)); // on cooldown by then
        assertEquals(AbilityPhase.COOLDOWN, timer.phase(200));
        assertEquals(910, timer.ticksLeft(200));
    }

    @Test
    void shorteningTakesTicksOffTheCooldown() {
        AbilityTimer timer = running();
        assertTrue(timer.shortenCooldown(200, 100));
        assertEquals(810, timer.ticksLeft(200));
    }

    @Test
    void shorteningNeverGoesPastNow() {
        AbilityTimer timer = running();
        assertTrue(timer.shortenCooldown(200, 5000));
        assertEquals(AbilityPhase.READY, timer.phase(200));
    }

    @Test
    void onlyACooldownCanBeShortened() {
        AbilityTimer timer = running();
        assertFalse(timer.shortenCooldown(50, 10)); // still active
        assertEquals(60, timer.ticksLeft(50));
    }
}
