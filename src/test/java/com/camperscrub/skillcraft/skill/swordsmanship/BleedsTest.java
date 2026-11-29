package com.camperscrub.skillcraft.skill.swordsmanship;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class BleedsTest {

    private static final UUID ALEX = UUID.fromString("00000000-0000-0000-0000-00000000000a");
    private static final UUID STEVE = UUID.fromString("00000000-0000-0000-0000-00000000000b");

    /** Ticks from {@code from} to {@code to} (inclusive) and counts every bleed tick. */
    private static int countTicks(Bleeds<String> bleeds, long from, long to) {
        int count = 0;
        for (long now = from; now <= to; now++) {
            count += bleeds.tick(now).size();
        }
        return count;
    }

    @Test
    void nothingTicksBeforeTheFirstHalfSecond() {
        Bleeds<String> bleeds = new Bleeds<>();
        bleeds.applyPassive("zombie", ALEX, 0.5, 0);
        assertEquals(0, countTicks(bleeds, 1, 9));
    }

    @Test
    void ticksEveryHalfSecondWithItsDamageAndOwner() {
        Bleeds<String> bleeds = new Bleeds<>();
        bleeds.applyPassive("zombie", ALEX, 0.5, 0);
        assertEquals(List.of(new Bleeds.BleedTick<>("zombie", ALEX, 0.5)), bleeds.tick(10));
        assertEquals(List.of(), bleeds.tick(15));
        assertEquals(1, bleeds.tick(20).size());
    }

    @Test
    void lastsFiveSecondsThenStops() {
        Bleeds<String> bleeds = new Bleeds<>();
        bleeds.applyPassive("zombie", ALEX, 0.5, 0);
        assertEquals(9, countTicks(bleeds, 1, 99), "ticks at 10, 20 … 90");
        assertTrue(bleeds.isBleeding("zombie"), "still one tick to go, at 100");
        assertEquals(1, countTicks(bleeds, 100, 100));
        assertFalse(bleeds.isBleeding("zombie"), "the 10th tick was the last");
    }

    @Test
    void aNewProcResetsTheTimerWithoutDelayingTheNextTick() {
        Bleeds<String> bleeds = new Bleeds<>();
        bleeds.applyPassive("zombie", ALEX, 0.5, 0);
        assertEquals(5, countTicks(bleeds, 1, 54));      // 10 … 50
        bleeds.applyPassive("zombie", ALEX, 0.5, 55);  // now lasts until 155
        assertEquals(1, bleeds.tick(60).size(), "the next tick stays at 60");
        assertEquals(9, countTicks(bleeds, 61, 300));  // 70 … 150
        assertFalse(bleeds.isBleeding("zombie"));
    }

    @Test
    void bleedsDontStack() {
        Bleeds<String> bleeds = new Bleeds<>();
        bleeds.applyPassive("zombie", ALEX, 0.5, 0);
        bleeds.applyPassive("zombie", ALEX, 0.5, 1);
        assertEquals(1, bleeds.tick(10).size());
    }

    @Test
    void aNewProcTakesTheNewDamageAndOwner() {
        Bleeds<String> bleeds = new Bleeds<>();
        bleeds.applyPassive("zombie", ALEX, 0.5, 0);
        bleeds.applyPassive("zombie", STEVE, 0.8, 5);
        assertEquals(List.of(new Bleeds.BleedTick<>("zombie", STEVE, 0.8)), bleeds.tick(10));
    }

    @Test
    void eachTargetBleedsOnItsOwn() {
        Bleeds<String> bleeds = new Bleeds<>();
        bleeds.applyPassive("zombie", ALEX, 0.5, 0);
        bleeds.applyPassive("skeleton", ALEX, 0.5, 5);
        assertEquals(List.of(new Bleeds.BleedTick<>("zombie", ALEX, 0.5)), bleeds.tick(10));
        assertEquals(List.of(new Bleeds.BleedTick<>("skeleton", ALEX, 0.5)), bleeds.tick(15));
    }

    @Test
    void removingATargetStopsItsBleed() {
        Bleeds<String> bleeds = new Bleeds<>();
        bleeds.applyPassive("zombie", ALEX, 0.5, 0);
        bleeds.remove("zombie");
        assertFalse(bleeds.isBleeding("zombie"));
        assertEquals(0, countTicks(bleeds, 1, 200));
    }
}
