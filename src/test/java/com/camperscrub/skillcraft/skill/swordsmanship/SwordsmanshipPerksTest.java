package com.camperscrub.skillcraft.skill.swordsmanship;

import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.tree.SkillTrees;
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

    @Test
    void everySwordsmanshipIdIsInTheTree() {
        for (String id : List.of(SwordsmanshipNodes.DEEP_CUTS, SwordsmanshipNodes.OPEN_WOUNDS,
                SwordsmanshipNodes.LINGERING_WOUNDS, SwordsmanshipNodes.THIN_BLOOD, SwordsmanshipNodes.HARDENED_BLADES,
                SwordsmanshipNodes.KEEN_EDGE, SwordsmanshipNodes.SWIFT_BLADE, SwordsmanshipNodes.EXECUTIONER,
                SwordsmanshipNodes.RIPOSTE, SwordsmanshipNodes.LUNGE, SwordsmanshipNodes.WIDE_SPREAD,
                SwordsmanshipNodes.BLOODRUSH, SwordsmanshipNodes.WHIRLWIND)) {
            assertTrue(SkillTrees.of(Skill.SWORDSMANSHIP).node(id).isPresent(), id);
        }
        for (String id : List.of(SwordsmanshipNodes.CRIPPLING_CUTS, SwordsmanshipNodes.BLADE_DANCER,
                SwordsmanshipNodes.EXSANGUINATE)) {
            assertTrue(SkillTrees.SWORDSMANSHIP.capstones().stream().anyMatch(c -> c.id().equals(id)), id);
        }
    }
}
