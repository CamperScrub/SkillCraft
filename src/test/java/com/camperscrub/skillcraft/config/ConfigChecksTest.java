package com.camperscrub.skillcraft.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ConfigChecksTest {

    @Test
    void theDefaultsPass() {
        assertDoesNotThrow(() -> Config.parse("{}"));
    }

    @Test
    void negativeNumbersAreRefused() {
        assertThrows(IllegalArgumentException.class, () -> Config.parse("{\"mining\": {\"jackpotYield\": -5}}"));
        assertThrows(IllegalArgumentException.class, () -> Config.parse("{\"passives\": {\"sweepBaseLogs\": -1}}"));
    }

    @Test
    void chancesAboveOneAreRefused() {
        assertThrows(IllegalArgumentException.class, () -> Config.parse("{\"mining\": {\"jackpotChance\": 5}}"));
        assertThrows(IllegalArgumentException.class,
                () -> Config.parse("{\"swordsmanship\": {\"lungeHealth\": 1.5}}"));
    }

    @Test
    void rangesAreCapped() {
        assertThrows(IllegalArgumentException.class, () -> Config.parse("{\"mining\": {\"detonateRange\": 500}}"));
    }

    @Test
    void aYLevelMayBeNegative() {
        assertEquals(-32, Config.parse("{\"mining\": {\"deepDwellerBelowY\": -32}}").mining.deepDwellerBelowY);
    }
}
