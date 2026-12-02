package com.camperscrub.skillcraft.ability;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AbilityDisplayTest {

    private static final float DELTA = 1e-6f;
    private static final long COOLDOWN = (long) AbilityTimings.cooldownSeconds() * AbilityTimings.TICKS_PER_SECOND;

    private static AbilityMirror.Status status(AbilityPhase phase, long ticksLeft) {
        return new AbilityMirror.Status(phase, ticksLeft, 280); // a 14-second ability
    }

    @Test
    void anActiveBarDrainsFromFull() {
        assertEquals(1.0f, AbilityDisplay.barFill(status(AbilityPhase.ACTIVE, 280)), DELTA);
        assertEquals(0.5f, AbilityDisplay.barFill(status(AbilityPhase.ACTIVE, 140)), DELTA);
        assertEquals(0.0f, AbilityDisplay.barFill(status(AbilityPhase.ACTIVE, 0)), DELTA);
    }

    @Test
    void aCooldownBarRefillsFromEmpty() {
        assertEquals(0.0f, AbilityDisplay.barFill(status(AbilityPhase.COOLDOWN, COOLDOWN)), DELTA, "just started");
        assertEquals(0.25f, AbilityDisplay.barFill(status(AbilityPhase.COOLDOWN, COOLDOWN * 3 / 4)), DELTA);
        assertEquals(1.0f, AbilityDisplay.barFill(status(AbilityPhase.COOLDOWN, 0)), DELTA, "ready again");
    }

    @Test
    void readyAndReadiedHaveNoBar() {
        assertEquals(0.0f, AbilityDisplay.barFill(status(AbilityPhase.READY, 0)), DELTA);
        assertEquals(0.0f, AbilityDisplay.barFill(status(AbilityPhase.READIED, 60)), DELTA);
    }

    @Test
    void theBarNeverGoesOutsideZeroToOne() {
        assertEquals(1.0f, AbilityDisplay.barFill(status(AbilityPhase.ACTIVE, 400)), DELTA, "a late status from the server");
        assertEquals(0.0f, AbilityDisplay.barFill(new AbilityMirror.Status(AbilityPhase.ACTIVE, 10, 0)), DELTA,
                "no active length known yet");
    }

    @Test
    void activeTimeShowsWholeSecondsRoundedUp() {
        assertEquals("14s", AbilityDisplay.timeLeft(status(AbilityPhase.ACTIVE, 280)));
        assertEquals("14s", AbilityDisplay.timeLeft(status(AbilityPhase.ACTIVE, 261)));
        assertEquals("1s", AbilityDisplay.timeLeft(status(AbilityPhase.ACTIVE, 1)));
    }

    @Test
    void cooldownTimeShowsMinutesAndSeconds() {
        assertEquals("4:00", AbilityDisplay.timeLeft(status(AbilityPhase.COOLDOWN, COOLDOWN)));
        assertEquals("3:12", AbilityDisplay.timeLeft(status(AbilityPhase.COOLDOWN, 192 * 20)));
        assertEquals("0:01", AbilityDisplay.timeLeft(status(AbilityPhase.COOLDOWN, 5)));
    }

    @Test
    void readyAndReadiedShowNoTime() {
        assertEquals("", AbilityDisplay.timeLeft(status(AbilityPhase.READY, 0)));
        assertEquals("", AbilityDisplay.timeLeft(status(AbilityPhase.READIED, 60)));
    }

    @Test
    void theMirrorReportsTicksLeftAndNeverBelowZero() {
        AbilityMirror mirror = new AbilityMirror();
        assertEquals(new AbilityMirror.Status(AbilityPhase.READY, 0, 0), mirror.status("super_breaker", 0),
                "nothing from the server yet");
        mirror.update("super_breaker", AbilityPhase.ACTIVE, 100, 280, 280);
        assertEquals(new AbilityMirror.Status(AbilityPhase.ACTIVE, 180, 280), mirror.status("super_breaker", 200));
        assertEquals(0, mirror.status("super_breaker", 500).ticksLeft());
    }
}
