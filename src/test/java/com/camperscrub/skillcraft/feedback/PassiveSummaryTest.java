package com.camperscrub.skillcraft.feedback;

import com.camperscrub.skillcraft.skill.Skill;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class PassiveSummaryTest {

    private static PassiveSummary named(Skill skill, String id) {
        return PassiveSummary.of(skill).stream().filter(p -> p.id().equals(id)).findFirst().orElseThrow();
    }

    @Test
    void sweepsNextStepIsItsUnlockThenEveryHundredLevels() {
        PassiveSummary sweep = named(Skill.WOODCUTTING, "sweep");
        assertEquals(Optional.of(new PassiveSummary.Step(400, "10 logs")), sweep.nextStep(120, 1000));
        assertEquals(Optional.of(new PassiveSummary.Step(500, "20 logs")), sweep.nextStep(450, 1000));
        assertEquals(Optional.empty(), sweep.nextStep(1000, 1000));
    }

    @Test
    void everySkillHasItsPassives() {
        for (Skill skill : Skill.values()) {
            assertEquals(skill == Skill.HERBALISM ? 3 : 2, PassiveSummary.of(skill).size(), skill.id());
        }
    }
}
