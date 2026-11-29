package com.camperscrub.skillcraft.skill.excavation;

import com.camperscrub.skillcraft.proc.ChanceSource;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class TreasureRollTest {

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

    @Test
    void legendaryIsCheckedFirst() {
        Scripted random = new Scripted(0.0);
        assertEquals(Optional.of(TreasureTier.LEGENDARY), TreasureRoll.roll(1000, 0, random));
        assertEquals(1, random.drawn, "stops drawing after a hit");
    }

    @Test
    void fallsThroughToTheFirstTierThatHits() {
        // Legendary, Epic and Rare miss; Uncommon (0.11% at level 1000) hits with 0.001.
        Scripted random = new Scripted(0.5, 0.5, 0.5, 0.001);
        assertEquals(Optional.of(TreasureTier.UNCOMMON), TreasureRoll.roll(1000, 0, random));
        assertEquals(4, random.drawn);
    }

    @Test
    void commonIsCheckedLast() {
        Scripted random = new Scripted(0.5, 0.5, 0.5, 0.5, 0.003); // Common is 0.45%
        assertEquals(Optional.of(TreasureTier.COMMON), TreasureRoll.roll(0, 0, random));
    }

    @Test
    void nothingIfEveryTierMisses() {
        Scripted random = new Scripted(0.5, 0.5, 0.5, 0.5, 0.5);
        assertEquals(Optional.empty(), TreasureRoll.roll(1000, 0, random));
        assertEquals(5, random.drawn, "one draw per tier, Mythic never");
    }

    @Test
    void theSameNumberCanMissAtLowLevelAndHitAtHighLevel() {
        // 0.001 is above Uncommon's 0.011% at level 0, but below its 0.11% at level 1000.
        assertEquals(Optional.empty(), TreasureRoll.roll(0, 0, new Scripted(0.5, 0.5, 0.5, 0.001, 0.5)));
        assertEquals(Optional.of(TreasureTier.UNCOMMON), TreasureRoll.roll(1000, 0, new Scripted(0.5, 0.5, 0.5, 0.001)));
    }
}
