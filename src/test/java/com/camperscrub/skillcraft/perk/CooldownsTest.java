package com.camperscrub.skillcraft.perk;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CooldownsTest {

    @Test
    void readyUntilStarted() {
        Cooldowns<String> cooldowns = new Cooldowns<>();
        assertTrue(cooldowns.isReady("sam", 500));
        assertEquals(0, cooldowns.ticksLeft("sam", 500));
    }

    @Test
    void countsDownAndIsReadyExactlyAtTheEnd() {
        Cooldowns<String> cooldowns = new Cooldowns<>();
        cooldowns.start("sam", 100, 1200);

        assertEquals(1200, cooldowns.ticksLeft("sam", 100));
        assertEquals(1, cooldowns.ticksLeft("sam", 1299));
        assertTrue(cooldowns.isReady("sam", 1300));
    }

    @Test
    void eachKeyHasItsOwn() {
        Cooldowns<String> cooldowns = new Cooldowns<>();
        cooldowns.start("sam", 0, 100);
        assertTrue(cooldowns.isReady("alex", 50));
    }
}
