package com.camperscrub.skillcraft.skill.swordsmanship;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class BleedsTest {

    private static final UUID ALEX = UUID.fromString("00000000-0000-0000-0000-00000000000a");
    private static final UUID STEVE = UUID.fromString("00000000-0000-0000-0000-00000000000b");

    /** Serrated Strikes' bleeds last as long as passive ones. */
    private static final long FULL = Rupture.DURATION_TICKS;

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
        bleeds.applyPassive("zombie", ALEX, 0.5, 1, 0);
        assertEquals(0, countTicks(bleeds, 1, 9));
    }

    @Test
    void ticksEveryHalfSecondWithItsDamageAndOwner() {
        Bleeds<String> bleeds = new Bleeds<>();
        bleeds.applyPassive("zombie", ALEX, 0.5, 1, 0);
        assertEquals(List.of(new Bleeds.BleedTick<>("zombie", ALEX, 0.5)), bleeds.tick(10));
        assertEquals(List.of(), bleeds.tick(15));
        assertEquals(1, bleeds.tick(20).size());
    }

    @Test
    void lastsFiveSecondsThenStops() {
        Bleeds<String> bleeds = new Bleeds<>();
        bleeds.applyPassive("zombie", ALEX, 0.5, 1, 0);
        assertEquals(9, countTicks(bleeds, 1, 99), "ticks at 10, 20 … 90");
        assertTrue(bleeds.isBleeding("zombie"), "still one tick to go, at 100");
        assertEquals(1, countTicks(bleeds, 100, 100));
        assertFalse(bleeds.isBleeding("zombie"), "the 10th tick was the last");
    }

    @Test
    void aNewProcResetsTheTimerWithoutDelayingTheNextTick() {
        Bleeds<String> bleeds = new Bleeds<>();
        bleeds.applyPassive("zombie", ALEX, 0.5, 1, 0);
        assertEquals(5, countTicks(bleeds, 1, 54));      // 10 … 50
        bleeds.applyPassive("zombie", ALEX, 0.5, 1, 55);  // now lasts until 155
        assertEquals(1, bleeds.tick(60).size(), "the next tick stays at 60");
        assertEquals(9, countTicks(bleeds, 61, 300));  // 70 … 150
        assertFalse(bleeds.isBleeding("zombie"));
    }

    @Test
    void bleedsDontStack() {
        Bleeds<String> bleeds = new Bleeds<>();
        bleeds.applyPassive("zombie", ALEX, 0.5, 1, 0);
        bleeds.applyPassive("zombie", ALEX, 0.5, 1, 1);
        assertEquals(1, bleeds.tick(10).size());
    }

    @Test
    void aNewProcTakesTheNewDamageAndOwner() {
        Bleeds<String> bleeds = new Bleeds<>();
        bleeds.applyPassive("zombie", ALEX, 0.5, 1, 0);
        bleeds.applyPassive("zombie", STEVE, 0.8, 1, 5);
        assertEquals(List.of(new Bleeds.BleedTick<>("zombie", STEVE, 0.8)), bleeds.tick(10));
    }

    @Test
    void eachTargetBleedsOnItsOwn() {
        Bleeds<String> bleeds = new Bleeds<>();
        bleeds.applyPassive("zombie", ALEX, 0.5, 1, 0);
        bleeds.applyPassive("skeleton", ALEX, 0.5, 1, 5);
        assertEquals(List.of(new Bleeds.BleedTick<>("zombie", ALEX, 0.5)), bleeds.tick(10));
        assertEquals(List.of(new Bleeds.BleedTick<>("skeleton", ALEX, 0.5)), bleeds.tick(15));
    }

    @Test
    void removingATargetStopsItsBleed() {
        Bleeds<String> bleeds = new Bleeds<>();
        bleeds.applyPassive("zombie", ALEX, 0.5, 1, 0);
        bleeds.remove("zombie");
        assertFalse(bleeds.isBleeding("zombie"));
        assertEquals(0, countTicks(bleeds, 1, 200));
    }

    // ---- Serrated Strikes: ability bleeds ----

    @Test
    void abilityBleedsStackUpToTheMax() {
        Bleeds<String> bleeds = new Bleeds<>();
        bleeds.applyAbility("zombie", ALEX, 0.75, 3, FULL, 0);
        bleeds.applyAbility("zombie", ALEX, 0.75, 3, FULL, 1);
        bleeds.applyAbility("zombie", ALEX, 0.75, 3, FULL, 2);
        assertEquals(3, bleeds.count("zombie"));
        bleeds.applyAbility("zombie", ALEX, 0.75, 3, FULL, 3);
        assertEquals(3, bleeds.count("zombie"), "never more than the max");
    }

    @Test
    void eachAbilityBleedHasItsOwnTimer() {
        Bleeds<String> bleeds = new Bleeds<>();
        bleeds.applyAbility("zombie", ALEX, 0.75, 2, FULL, 0);  // ticks 10 … 100
        bleeds.applyAbility("zombie", ALEX, 0.75, 2, FULL, 35); // ticks 45 … 135
        assertEquals(4, countTicks(bleeds, 1, 44));             // the first at 10 … 40
        assertEquals(1, bleeds.tick(45).size(), "only the second ticks at 45");
        assertEquals(15, countTicks(bleeds, 46, 300));          // first 50 … 100, second 55 … 135
        assertFalse(bleeds.isBleeding("zombie"));
    }

    @Test
    void whenFullAHitRefreshesTheBleedEndingSoonest() {
        Bleeds<String> bleeds = new Bleeds<>();
        bleeds.applyAbility("zombie", ALEX, 0.75, 2, FULL, 0);  // would end at 100
        bleeds.applyAbility("zombie", ALEX, 0.75, 2, FULL, 50); // ends at 150
        assertEquals(5, countTicks(bleeds, 1, 54));             // the first bleed at 10 … 50
        bleeds.applyAbility("zombie", ALEX, 0.75, 2, FULL, 55); // first now ends at 155, next tick still 60
        assertEquals(2, bleeds.count("zombie"));
        assertEquals(20, countTicks(bleeds, 56, 300), "both tick at 60 … 150");
    }

    @Test
    void aRefreshNeverShortensABleed() {
        Bleeds<String> bleeds = new Bleeds<>();
        bleeds.applyAbility("zombie", ALEX, 0.75, 1, FULL, 0); // ends at 100
        bleeds.applyAbility("zombie", ALEX, 0.75, 1, 20, 5);   // a short one (a spread) would end at 25
        assertEquals(10, countTicks(bleeds, 1, 300), "still ticks at 10 … 100");
    }

    @Test
    void anAbilityHitTakesOverThePassiveBleedWhenFull() {
        Bleeds<String> bleeds = new Bleeds<>();
        bleeds.applyPassive("zombie", ALEX, 0.5, 1, 0);
        bleeds.applyAbility("zombie", ALEX, 0.75, 1, FULL, 5);
        assertEquals(1, bleeds.count("zombie"));
        assertEquals(List.of(new Bleeds.BleedTick<>("zombie", ALEX, 0.75)), bleeds.tick(10),
                "the ability's damage, and the passive's next tick wasn't delayed");
    }

    @Test
    void aPassiveAndAnAbilityBleedCanShareATargetBelowTheMax() {
        Bleeds<String> bleeds = new Bleeds<>();
        bleeds.applyAbility("zombie", ALEX, 0.75, 2, FULL, 0);
        bleeds.applyPassive("zombie", ALEX, 0.5, 2, 1);
        assertEquals(2, bleeds.count("zombie"));
    }

    @Test
    void passiveProcsDoNothingWhileAbilityBleedsFillTheStacks() {
        Bleeds<String> bleeds = new Bleeds<>();
        bleeds.applyAbility("zombie", ALEX, 0.75, 2, FULL, 0);
        bleeds.applyAbility("zombie", ALEX, 0.75, 2, FULL, 0);
        bleeds.applyPassive("zombie", ALEX, 0.5, 2, 1);
        assertEquals(2, bleeds.count("zombie"));
        countTicks(bleeds, 1, 100); // both ability bleeds run out
        bleeds.applyPassive("zombie", ALEX, 0.5, 2, 101);
        assertEquals(1, bleeds.count("zombie"), "once they expire, passive procs work again");
    }

    @Test
    void afterTheAbilityATargetDropsBackToOnePassiveBleed() {
        Bleeds<String> bleeds = new Bleeds<>();
        for (int hit = 0; hit < 3; hit++) {
            bleeds.applyAbility("zombie", ALEX, 1.5, 3, FULL, hit);
        }
        // The ability ends; the player keeps hitting and Rupture keeps proccing.
        for (long now = 3; now <= 300; now++) {
            bleeds.applyPassive("zombie", ALEX, 1.0, 3, now);
            bleeds.tick(now);
        }
        assertEquals(1, bleeds.count("zombie"));
    }

    // ---- Spreading on kill ----

    @Test
    void ownersListsEveryPlayerBleedingATargetOnce() {
        Bleeds<String> bleeds = new Bleeds<>();
        bleeds.applyPassive("zombie", ALEX, 0.5, 3, 0);
        bleeds.applyAbility("zombie", STEVE, 0.75, 3, FULL, 0);
        bleeds.applyAbility("zombie", STEVE, 0.75, 3, FULL, 1);
        assertEquals(List.of(ALEX, STEVE), bleeds.owners("zombie"));
        assertEquals(List.of(), bleeds.owners("skeleton"));
    }

    @Test
    void longestTimeLeftIsTheOwnersLongestBleed() {
        Bleeds<String> bleeds = new Bleeds<>();
        bleeds.applyAbility("zombie", ALEX, 0.75, 3, FULL, 0);  // ends at 100
        bleeds.applyAbility("zombie", ALEX, 0.75, 3, FULL, 30); // ends at 130
        assertEquals(80, bleeds.longestTimeLeft("zombie", ALEX, 50));
    }

    @Test
    void longestTimeLeftCountsThePassiveBleedToo() {
        Bleeds<String> bleeds = new Bleeds<>();
        bleeds.applyAbility("zombie", ALEX, 0.75, 2, FULL, 0); // ends at 100
        bleeds.applyPassive("zombie", ALEX, 0.5, 2, 40);       // ends at 140
        assertEquals(90, bleeds.longestTimeLeft("zombie", ALEX, 50));
    }

    @Test
    void longestTimeLeftIgnoresOtherPlayersBleeds() {
        Bleeds<String> bleeds = new Bleeds<>();
        bleeds.applyAbility("zombie", ALEX, 0.75, 3, FULL, 0);   // ends at 100
        bleeds.applyAbility("zombie", STEVE, 0.75, 3, FULL, 40); // ends at 140, but it's Steve's
        assertEquals(50, bleeds.longestTimeLeft("zombie", ALEX, 50));
    }

    @Test
    void longestTimeLeftIsZeroWithoutABleed() {
        Bleeds<String> bleeds = new Bleeds<>();
        assertEquals(0, bleeds.longestTimeLeft("zombie", ALEX, 0));
        bleeds.applyAbility("zombie", STEVE, 0.75, 1, FULL, 0);
        assertEquals(0, bleeds.longestTimeLeft("zombie", ALEX, 0), "only Steve's bleed");
    }

    @Test
    void aSpreadBleedFirstTicksWhenItsArcLands() {
        Bleeds<String> bleeds = new Bleeds<>();
        bleeds.applyAbility("zombie", ALEX, 0.75, 3, FULL, 0, 14); // the blood takes 14 ticks to fly there
        assertEquals(0, countTicks(bleeds, 1, 13), "nothing before the blood arrives");
        assertEquals(1, bleeds.tick(14).size(), "starts bleeding as it lands");
        assertEquals(1, bleeds.tick(24).size(), "then every half second as usual");
    }

    @Test
    void anArcOntoAnAlreadyBleedingMobDoesntDelayItsBleeds() {
        Bleeds<String> bleeds = new Bleeds<>();
        bleeds.applyAbility("zombie", ALEX, 0.75, 1, FULL, 0);      // ticks at 10, 20 …
        bleeds.applyAbility("zombie", ALEX, 0.75, 1, FULL, 5, 14); // full: refreshes, keeping its next tick
        assertEquals(1, countTicks(bleeds, 6, 10), "still ticks at 10");
    }
}
