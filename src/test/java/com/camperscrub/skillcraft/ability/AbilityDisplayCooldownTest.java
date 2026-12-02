package com.camperscrub.skillcraft.ability;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AbilityDisplayCooldownTest {

    private static final float DELTA = 0.0001f;

    @Test
    void aShortenedCooldownStillStartsEmpty() {
        // Quick Recovery 3 + Mastery: 84 s = 1680 ticks.
        AbilityMirror.Status status = new AbilityMirror.Status(AbilityPhase.COOLDOWN, 1680, 280, 1680);
        assertEquals(0.0f, AbilityDisplay.barFill(status), DELTA);
    }

    @Test
    void halfwayThroughAShortCooldownIsHalfFull() {
        AbilityMirror.Status status = new AbilityMirror.Status(AbilityPhase.COOLDOWN, 840, 280, 1680);
        assertEquals(0.5f, AbilityDisplay.barFill(status), DELTA);
    }

    @Test
    void theMirrorKeepsTheCooldownLengthTheServerSent() {
        AbilityMirror mirror = new AbilityMirror();
        mirror.update("super_breaker", AbilityPhase.COOLDOWN, 100, 1680, 280, 1680);
        assertEquals(1680, mirror.status("super_breaker", 100).cooldownTicks());
    }
}
