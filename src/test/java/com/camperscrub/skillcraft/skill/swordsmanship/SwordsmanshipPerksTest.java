package com.camperscrub.skillcraft.skill.swordsmanship;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class SwordsmanshipPerksTest {

    private static final UUID PLAYER = UUID.randomUUID();

    @Test
    void bladeDancerHitsEveryThirdHitInARow() {
        assertFalse(CritPerks.isDanceHit(1));
        assertFalse(CritPerks.isDanceHit(2));
        assertTrue(CritPerks.isDanceHit(3));
        assertFalse(CritPerks.isDanceHit(4));
        assertTrue(CritPerks.isDanceHit(6));
    }

    @Test
    void critMultiplierWithKeenEdgeAndBladeDancer() {
        assertEquals(1.5, CritPerks.multiplier(false, 0), 1e-9);  // vanilla
        assertEquals(1.7, CritPerks.multiplier(false, 4), 1e-9);  // Keen Edge 4/4
        assertEquals(2.0, CritPerks.multiplier(true, 0), 1e-9);   // Blade Dancer
        assertEquals(2.2, CritPerks.multiplier(true, 4), 1e-9);   // both
    }

    @Test
    void lingeringWoundsMakesBleedsLastHalfAsLongAgain() {
        assertEquals(100, SwordsmanshipNodes.bleedDuration(false));
        assertEquals(150, SwordsmanshipNodes.bleedDuration(true));
    }

    @Test
    void aLongerPassiveBleedTicksForLonger() {
        Bleeds<String> bleeds = new Bleeds<>();
        bleeds.applyPassive("zombie", PLAYER, 1, 1, 150, 0);
        int ticks = 0;
        for (long now = 0; now <= 200; now++) {
            ticks += bleeds.tick(now).size();
        }
        assertEquals(15, ticks); // 7.5 seconds at two ticks a second
        assertTrue(bleeds.targets().isEmpty());
    }

    @Test
    void targetsListsEveryoneBleeding() {
        Bleeds<String> bleeds = new Bleeds<>();
        bleeds.applyPassive("zombie", PLAYER, 1, 1, 0);
        bleeds.applyAbility("skeleton", PLAYER, 1, 3, 100, 0);
        assertEquals(List.of("zombie", "skeleton"), bleeds.targets());
    }
}
