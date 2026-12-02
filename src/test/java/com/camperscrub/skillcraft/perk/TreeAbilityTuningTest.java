package com.camperscrub.skillcraft.perk;

import com.camperscrub.skillcraft.ability.AbilityTimings;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TreeAbilityTuningTest {

    private static final double DELTA = 1e-9;

    @Test
    void nothingBoughtMeansTheBaseCooldown() {
        assertEquals(1.0, TreeAbilityTuning.cooldownMultiplier(0, false), DELTA);
    }

    @Test
    void quickRecoveryTakesTenPercentPerRank() {
        assertEquals(0.7, TreeAbilityTuning.cooldownMultiplier(3, false), DELTA);
    }

    @Test
    void masteryHalvesIt() {
        assertEquals(0.5, TreeAbilityTuning.cooldownMultiplier(0, true), DELTA);
    }

    @Test
    void bothMultiplyToSixtyFivePercentOff() {
        double multiplier = TreeAbilityTuning.cooldownMultiplier(3, true);
        assertEquals(0.35, multiplier, DELTA);
        assertEquals(84, AbilityTimings.cooldownSeconds() * multiplier, DELTA); // 240 s → 84 s
    }
}
