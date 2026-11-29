package com.camperscrub.skillcraft.skill.excavation;

import com.camperscrub.skillcraft.proc.ChanceSource;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class RefinedFindsTest {

    private static final double DELTA = 1e-9;

    /** Hands out the numbers it was given, in order, and counts how many were drawn. */
    private static final class Scripted implements ChanceSource {
        private final Deque<Double> numbers = new ArrayDeque<>();
        int drawn;

        Scripted(double... values) {
            for (double value : values) {
                numbers.add(value);
            }
        }

        @Override
        public double nextDouble() {
            drawn++;
            return numbers.isEmpty() ? 0.999 : numbers.remove();
        }
    }

    // ---- The chances ----

    @Test
    void nothingBeforeLevel400() {
        assertEquals(0, RefinedFinds.secondFindChance(0), DELTA);
        assertEquals(0, RefinedFinds.secondFindChance(399), DELTA);
        assertEquals(0, RefinedFinds.upgradeChance(399), DELTA);
    }

    @Test
    void startsAt20And10PercentAtLevel400() {
        assertEquals(0.20, RefinedFinds.secondFindChance(400), DELTA);
        assertEquals(0.10, RefinedFinds.upgradeChance(400), DELTA);
    }

    @Test
    void staysFlatBetweenSteps() {
        assertEquals(0.20, RefinedFinds.secondFindChance(499), DELTA);
        assertEquals(0.10, RefinedFinds.upgradeChance(499), DELTA);
    }

    @Test
    void stepsUpEvery100Levels() {
        assertEquals(0.25, RefinedFinds.secondFindChance(500), DELTA);
        assertEquals(0.125, RefinedFinds.upgradeChance(500), DELTA);
        assertEquals(0.40, RefinedFinds.secondFindChance(850), DELTA);
        assertEquals(0.20, RefinedFinds.upgradeChance(850), DELTA);
    }

    @Test
    void halfOfAllFindsArePairsAtLevel1000() {
        assertEquals(0.50, RefinedFinds.secondFindChance(1000), DELTA);
        assertEquals(0.25, RefinedFinds.upgradeChance(1000), DELTA);
    }

    // ---- The second find ----

    @Test
    void noSecondFindBeforeLevel400() {
        assertEquals(Optional.empty(), RefinedFinds.secondFind(TreasureTier.RARE, 399, new Scripted(0.0, 0.0)));
    }

    @Test
    void aMissStopsAfterOneDraw() {
        Scripted random = new Scripted(0.5); // 0.5 isn't under 20%
        assertEquals(Optional.empty(), RefinedFinds.secondFind(TreasureTier.RARE, 400, random));
        assertEquals(1, random.drawn, "no upgrade roll without a second find");
    }

    @Test
    void aSecondFindIsTheSameTierWhenTheUpgradeMisses() {
        Scripted random = new Scripted(0.1, 0.5); // second find (20%) hits, upgrade (10%) misses
        assertEquals(Optional.of(TreasureTier.RARE), RefinedFinds.secondFind(TreasureTier.RARE, 400, random));
        assertEquals(2, random.drawn);
    }

    @Test
    void anUpgradeMovesTheSecondItemUpOneTier() {
        Scripted random = new Scripted(0.1, 0.05);
        assertEquals(Optional.of(TreasureTier.EPIC), RefinedFinds.secondFind(TreasureTier.RARE, 400, random));
    }

    @Test
    void legendaryUpgradesToMythic() {
        Scripted random = new Scripted(0.0, 0.0);
        assertEquals(Optional.of(TreasureTier.MYTHIC), RefinedFinds.secondFind(TreasureTier.LEGENDARY, 1000, random));
    }

    @Test
    void level1000GivesASecondFindHalfTheTime() {
        assertEquals(Optional.of(TreasureTier.COMMON),
                RefinedFinds.secondFind(TreasureTier.COMMON, 1000, new Scripted(0.49, 0.999)));
        assertEquals(Optional.empty(), RefinedFinds.secondFind(TreasureTier.COMMON, 1000, new Scripted(0.5)));
    }

    // ---- Messages ----

    @Test
    void unlocksAtLevel400() {
        assertTrue(RefinedFinds.unlockedBetween(399, 400));
        assertTrue(RefinedFinds.unlockedBetween(350, 450));
        assertFalse(RefinedFinds.unlockedBetween(400, 401));
        assertFalse(RefinedFinds.unlockedBetween(300, 399));
    }

    @Test
    void improvesAtEachStepAfterUnlocking() {
        assertTrue(RefinedFinds.improvedBetween(499, 500));
        assertTrue(RefinedFinds.improvedBetween(999, 1000));
        assertFalse(RefinedFinds.improvedBetween(399, 400), "that's the unlock, not an improvement");
        assertFalse(RefinedFinds.improvedBetween(500, 599));
    }

    // ---- TreasureTier.next ----

    @Test
    void nextIsTheTierAbove() {
        assertEquals(TreasureTier.UNCOMMON, TreasureTier.COMMON.next());
        assertEquals(TreasureTier.MYTHIC, TreasureTier.LEGENDARY.next());
        assertEquals(TreasureTier.MYTHIC, TreasureTier.MYTHIC.next(), "Mythic is the top");
    }
}
