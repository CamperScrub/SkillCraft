package com.camperscrub.skillcraft.skill;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LevelStepsTest {

    private final LevelSteps steps = LevelSteps.PASSIVE; // unlock at 400, step every 100

    @Test
    void lockedBelowTheUnlockLevel() {
        assertFalse(steps.isUnlocked(399));
        assertEquals(0, steps.stepsPast(399));
        assertEquals(0, steps.valueAt(399, 1.0, 0.5));
        assertEquals(0, steps.valueAt(399, 10, 10));
    }

    @Test
    void flatBetweenStepsThenUpEachStep() {
        assertEquals(0, steps.stepsPast(400));
        assertEquals(0, steps.stepsPast(499));
        assertEquals(1, steps.stepsPast(500));
        assertEquals(6, steps.stepsPast(1000));
        assertEquals(1.0, steps.valueAt(499, 1.0, 0.5));
        assertEquals(4.0, steps.valueAt(1000, 1.0, 0.5));
        assertEquals(70, steps.valueAt(1000, 10, 10));
    }

    @Test
    void unlockOnlyWhenCrossingIt() {
        assertTrue(steps.unlockedBetween(399, 400));
        assertTrue(steps.unlockedBetween(100, 900));
        assertFalse(steps.unlockedBetween(400, 401));
        assertFalse(steps.unlockedBetween(10, 399));
    }

    @Test
    void improvementComparesTheValuesAfterUnlocking() {
        assertTrue(steps.improvedBetween(499, 500, level -> steps.valueAt(level, 1.0, 0.5)));
        assertFalse(steps.improvedBetween(500, 599, level -> steps.valueAt(level, 1.0, 0.5)));
        // The unlock itself isn't an improvement...
        assertFalse(steps.improvedBetween(399, 500, level -> steps.valueAt(level, 1.0, 0.5)));
        // ...and neither is a step a config sets to +0.
        assertFalse(steps.improvedBetween(499, 500, level -> steps.valueAt(level, 1.0, 0.0)));
    }

    @Test
    void rejectsNonsense() {
        assertThrows(IllegalArgumentException.class, () -> new LevelSteps(-1, 100));
        assertThrows(IllegalArgumentException.class, () -> new LevelSteps(400, 0));
    }
}
