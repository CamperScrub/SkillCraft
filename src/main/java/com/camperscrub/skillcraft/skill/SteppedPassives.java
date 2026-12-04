package com.camperscrub.skillcraft.skill;

import com.camperscrub.skillcraft.feedback.Numbers;
import com.camperscrub.skillcraft.feedback.SteppedPassive;
import com.camperscrub.skillcraft.skill.excavation.RefinedFinds;
import com.camperscrub.skillcraft.skill.herbalism.Regrowth;
import com.camperscrub.skillcraft.skill.mining.LuckyStrike;
import com.camperscrub.skillcraft.skill.swordsmanship.Stab;
import com.camperscrub.skillcraft.skill.woodcutting.Sweep;

import java.util.List;

/** Every passive that unlocks at a level and improves in steps, with what its "improved" message shows. */
public final class SteppedPassives {

    private SteppedPassives() {
    }

    public static List<SteppedPassive> all() {
        return List.of(
                new SteppedPassive(Skill.MINING, "lucky_strike", LuckyStrike::unlockedBetween, LuckyStrike::improvedBetween,
                        level -> List.of(Numbers.percent(LuckyStrike.chanceAtLevel(level)))),
                new SteppedPassive(Skill.WOODCUTTING, "sweep", Sweep::unlockedBetween, Sweep::improvedBetween,
                        level -> List.of(Sweep.logsAtLevel(level))),
                new SteppedPassive(Skill.EXCAVATION, "refined_finds", RefinedFinds::unlockedBetween, RefinedFinds::improvedBetween,
                        level -> List.of(Numbers.percent(RefinedFinds.secondFindChance(level)),
                                Numbers.percent(RefinedFinds.upgradeChance(level)))),
                new SteppedPassive(Skill.HERBALISM, "regrowth", Regrowth::unlockedBetween, Regrowth::improvedBetween,
                        level -> List.of(Numbers.percent(Regrowth.atLevel(level)))),
                new SteppedPassive(Skill.SWORDSMANSHIP, "stab", Stab::unlockedBetween, Stab::improvedBetween,
                        level -> List.of(Numbers.decimal(Stab.bonusDamage(level)))));
    }
}
