package com.camperscrub.skillcraft.ability;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AbilityTimerRestoreTest {

    @Test
    void ticksUntilReadyCountsTheRestOfTheRunAndTheCooldown() {
        AbilityTimer timer = new AbilityTimer();
        timer.ready(0, 80);
        timer.activate(10, 100, 4800);
        assertEquals(4900, timer.ticksUntilReady(10));
        assertEquals(4800, timer.ticksUntilReady(110));
        assertEquals(0, timer.ticksUntilReady(5000));
    }

    @Test
    void aRestoredCooldownRunsFromTheNewServersTicks() {
        AbilityTimer timer = new AbilityTimer();
        timer.restoreCooldown(20, 1000);
        assertEquals(AbilityPhase.COOLDOWN, timer.phase(20));
        assertEquals(1000, timer.ticksLeft(20));
        assertEquals(AbilityPhase.READY, timer.phase(1020));
    }
}
