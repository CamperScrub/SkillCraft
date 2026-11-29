package com.camperscrub.skillcraft.feedback;

import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.skill.mining.LuckyStrike;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class SteppedPassiveTest {

    /** Lucky Strike, with the level itself as the "improved" argument so the tests can see which level was used. */
    private static final SteppedPassive LUCKY_STRIKE = new SteppedPassive(Skill.MINING, "lucky_strike",
            LuckyStrike::unlockedBetween, LuckyStrike::improvedBetween, level -> List.of(level));

    @Test
    void unlockingShowsTheUnlockMessage() {
        assertEquals(Optional.of(new SteppedPassive.Message("skillcraft.unlock.lucky_strike", List.of())),
                LUCKY_STRIKE.messageFor(399, 400));
    }

    @Test
    void eachStepShowsTheImprovedMessageWithTheNewLevel() {
        assertEquals(Optional.of(new SteppedPassive.Message("skillcraft.improved.lucky_strike", List.of(500))),
                LUCKY_STRIKE.messageFor(499, 500));
    }

    @Test
    void levelsBetweenStepsShowNothing() {
        assertEquals(Optional.empty(), LUCKY_STRIKE.messageFor(400, 401));
        assertEquals(Optional.empty(), LUCKY_STRIKE.messageFor(100, 101));
    }

    @Test
    void jumpingPastTheUnlockAndAStepOnlyShowsTheUnlock() {
        assertEquals(Optional.of(new SteppedPassive.Message("skillcraft.unlock.lucky_strike", List.of())),
                LUCKY_STRIKE.messageFor(350, 550));
    }
}
