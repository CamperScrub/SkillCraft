package com.camperscrub.skillcraft.feedback;

import com.camperscrub.skillcraft.skill.Skill;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SkillPaletteTest {

    @Test
    void darkenScalesEachChannel() {
        assertEquals(0x808080, SkillPalette.darken(0xFFFFFF, 128 / 255.0));
        assertEquals(0x000000, SkillPalette.darken(0x3D7EE0, 0));
        assertEquals(0x3D7EE0, SkillPalette.darken(0x3D7EE0, 1));
        assertEquals(0x0F0000, SkillPalette.darken(0x1E0000, 0.5), "channels don't bleed into each other");
    }

    @Test
    void miningsShadeIsCloseToTheMockup() {
        assertEquals(0x2B589D, SkillPalette.of(Skill.MINING).shade());
    }

    @Test
    void everySkillHasADistinctColour() {
        long distinct = java.util.Arrays.stream(Skill.values()).map(s -> SkillPalette.of(s).fill()).distinct().count();
        assertEquals(Skill.values().length, (int) distinct);
    }
}
