package com.camperscrub.skillcraft.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TicksTest {

    @Test
    void convertsSecondsToTicksAndBack() {
        assertEquals(4800, Ticks.ofSeconds(240));
        assertEquals(0.5, Ticks.toSeconds(10));
    }

    @Test
    void countdownsRoundUpSoTheyNeverShowZeroEarly() {
        assertEquals(1, Ticks.toSecondsRoundedUp(1));
        assertEquals(1, Ticks.toSecondsRoundedUp(20));
        assertEquals(2, Ticks.toSecondsRoundedUp(21));
        assertEquals(0, Ticks.toSecondsRoundedUp(0));
    }

    @Test
    void formatsMinutesAndSeconds() {
        assertEquals("3:12", Ticks.minutesAndSeconds(192));
        assertEquals("0:05", Ticks.minutesAndSeconds(5));
        assertEquals("0:01", Ticks.countdown(3));
        assertEquals("4:00", Ticks.countdown(Ticks.ofSeconds(240)));
    }
}
