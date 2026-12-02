package com.camperscrub.skillcraft.feedback;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SkillTierTest {

    @Test
    void framesUpgradeAtTheMilestones() {
        assertEquals(SkillTier.NONE, SkillTier.forLevel(0));
        assertEquals(SkillTier.NONE, SkillTier.forLevel(249));
        assertEquals(SkillTier.BRONZE, SkillTier.forLevel(250));
        assertEquals(SkillTier.SILVER, SkillTier.forLevel(500));
        assertEquals(SkillTier.GOLD, SkillTier.forLevel(999));
        assertEquals(SkillTier.DIAMOND, SkillTier.forLevel(1000));
    }
}
