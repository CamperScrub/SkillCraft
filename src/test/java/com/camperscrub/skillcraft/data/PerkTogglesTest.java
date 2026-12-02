package com.camperscrub.skillcraft.data;

import com.camperscrub.skillcraft.skill.Skill;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PerkTogglesTest {

    @Test
    void perksAreOnUntilSwitchedOff() {
        assertTrue(PerkToggles.EMPTY.isOn(Skill.WOODCUTTING, "sawmill"));
    }

    @Test
    void flippingTwiceTurnsItBackOn() {
        PerkToggles off = PerkToggles.EMPTY.flipped(Skill.WOODCUTTING, "sawmill");
        assertFalse(off.isOn(Skill.WOODCUTTING, "sawmill"));
        assertTrue(PerkToggles.EMPTY.isOn(Skill.WOODCUTTING, "sawmill")); // the old one is untouched
        assertTrue(off.flipped(Skill.WOODCUTTING, "sawmill").isOn(Skill.WOODCUTTING, "sawmill"));
    }

    @Test
    void togglesArePerSkill() {
        PerkToggles off = PerkToggles.EMPTY.flipped(Skill.WOODCUTTING, "sawmill");
        assertTrue(off.isOn(Skill.EXCAVATION, "sawmill"));
    }
}
