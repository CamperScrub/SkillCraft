package com.camperscrub.skillcraft.tree;

import com.camperscrub.skillcraft.skill.Skill;
import org.junit.jupiter.api.Test;

import java.util.OptionalInt;

import static org.junit.jupiter.api.Assertions.*;

class SkillPointRulesTest {

    private final SkillPointRules rules = new SkillPointRules();

    @Test
    void oneHundredAndFiftyPointsByLevelOneThousand() {
        assertEquals(0, rules.pointsAt(0));
        assertEquals(0, rules.pointsAt(6));
        assertEquals(1, rules.pointsAt(7));
        assertEquals(4, rules.pointsAt(30));
        assertEquals(15, rules.pointsAt(100));
        assertEquals(37, rules.pointsAt(250)); // milestones give no extra points
        assertEquals(150, rules.pointsAt(1000));
        assertEquals(150, rules.pointsAt(1200)); // never more than the max
    }

    @Test
    void aMaxedSkillCanOwnItsWholeTree() {
        for (Skill skill : Skill.values()) {
            assertEquals(rules.pointsAt(SkillPointRules.MAX_LEVEL), SkillTrees.of(skill).totalCost(), skill.id());
        }
    }

    @Test
    void pointsEarnedAcrossLevels() {
        assertEquals(0, rules.pointsEarned(11, 12));
        assertEquals(1, rules.pointsEarned(6, 7));
        assertEquals(150, rules.pointsEarned(0, 1000));
    }

    @Test
    void milestoneCrossing() {
        assertEquals(OptionalInt.of(250), rules.milestoneCrossed(249, 250));
        assertEquals(OptionalInt.of(1000), rules.milestoneCrossed(0, 1000)); // highest wins
        assertEquals(OptionalInt.empty(), rules.milestoneCrossed(250, 260)); // already reached before
        assertEquals(OptionalInt.empty(), rules.milestoneCrossed(10, 20));
    }
}
