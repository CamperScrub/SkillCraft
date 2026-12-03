package com.camperscrub.skillcraft.data;

import com.camperscrub.skillcraft.skill.NodeRef;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.skill.woodcutting.WoodcuttingNodes;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class PerkTogglesTest {

    @Test
    void perksAreOnUntilSwitchedOff() {
        assertTrue(PerkToggles.EMPTY.isOn(WoodcuttingNodes.SAWMILL));
    }

    @Test
    void flippingTwiceTurnsItBackOn() {
        PerkToggles off = PerkToggles.EMPTY.flipped(WoodcuttingNodes.SAWMILL);
        assertFalse(off.isOn(WoodcuttingNodes.SAWMILL));
        assertTrue(PerkToggles.EMPTY.isOn(WoodcuttingNodes.SAWMILL)); // the old one is untouched
        assertTrue(off.flipped(WoodcuttingNodes.SAWMILL).isOn(WoodcuttingNodes.SAWMILL));
    }

    @Test
    void togglesArePerSkill() {
        PerkToggles off = PerkToggles.EMPTY.flipped(WoodcuttingNodes.SAWMILL);
        assertTrue(off.isOn(new NodeRef(Skill.EXCAVATION, "sawmill")));
    }

    /** Saved worlds store "skill:node", so the format can't change. */
    @Test
    void storedByKey() {
        assertEquals(Set.of("woodcutting:sawmill"), PerkToggles.EMPTY.flipped(WoodcuttingNodes.SAWMILL).off());
    }
}
