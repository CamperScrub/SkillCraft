package com.camperscrub.skillcraft.tree;

import org.junit.jupiter.api.Test;

import java.util.OptionalInt;

import static org.junit.jupiter.api.Assertions.*;

class SkillPointRulesTest {

    private final SkillPointRules rules = new SkillPointRules();

    @Test
    void pointsAtMatchTheDesignDoc() {
        assertEquals(0, rules.pointsAt(0));
        assertEquals(0, rules.pointsAt(9));
        assertEquals(1, rules.pointsAt(10));
        assertEquals(25, rules.pointsAt(250));   // milestones give no points any more
        assertEquals(100, rules.pointsAt(1000));
    }

    @Test
    void pointsEarnedAcrossLevels() {
        assertEquals(0, rules.pointsEarned(11, 12));
        assertEquals(1, rules.pointsEarned(9, 10));
        assertEquals(1, rules.pointsEarned(249, 250)); // just the regular point
        assertEquals(100, rules.pointsEarned(0, 1000));
    }

    @Test
    void milestoneCrossing() {
        assertEquals(OptionalInt.of(250), rules.milestoneCrossed(249, 250));
        assertEquals(OptionalInt.of(1000), rules.milestoneCrossed(0, 1000)); // highest wins
        assertEquals(OptionalInt.empty(), rules.milestoneCrossed(250, 260)); // already reached before
        assertEquals(OptionalInt.empty(), rules.milestoneCrossed(10, 20));
    }
}
