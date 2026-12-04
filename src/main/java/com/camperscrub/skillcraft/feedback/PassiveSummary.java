package com.camperscrub.skillcraft.feedback;

import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.skill.excavation.RefinedFinds;
import com.camperscrub.skillcraft.skill.herbalism.Regrowth;
import com.camperscrub.skillcraft.skill.excavation.TreasureChances;
import com.camperscrub.skillcraft.skill.mining.LuckyStrike;
import com.camperscrub.skillcraft.skill.swordsmanship.Rupture;
import com.camperscrub.skillcraft.skill.swordsmanship.Stab;
import com.camperscrub.skillcraft.skill.woodcutting.Sweep;
import com.camperscrub.skillcraft.yield.LevelYield;

import java.util.List;
import java.util.Optional;
import java.util.function.IntFunction;

/**
 * Each skill's passives as the skills screen shows them: the value now and when it next changes.
 * Pure logic: no Minecraft classes. Names are translation keys ({@code skillcraft.passive.<id>}).
 *
 * @param id          the passive's id, for its name
 * @param unlockLevel the level it starts working at
 * @param value       its value at a level, as shown ("+42.5 Yield", "20 logs")
 */
public record PassiveSummary(String id, int unlockLevel, IntFunction<String> value) {

    /** When the value next changes: the level and the new value. */
    public record Step(int level, String value) {
    }

    public String nameKey() {
        return "skillcraft.passive." + id;
    }

    /**
     * The next level above {@code level} (up to {@code maxLevel}) where the shown value changes,
     * or empty once it's at its best. Passives that grow every level show the next level.
     */
    public Optional<Step> nextStep(int level, int maxLevel) {
        String now = level < unlockLevel ? null : value.apply(level);
        for (int next = level + 1; next <= maxLevel; next++) {
            if (next < unlockLevel) {
                continue;
            }
            String then = value.apply(next);
            if (!then.equals(now)) {
                return Optional.of(new Step(next, then));
            }
        }
        return Optional.empty();
    }

    public static List<PassiveSummary> of(Skill skill) {
        return switch (skill) {
            case MINING -> List.of(
                    yieldPassive("bountiful_veins"),
                    new PassiveSummary("lucky_strike", LuckyStrike.UNLOCK_LEVEL,
                            level -> Numbers.percent(LuckyStrike.chanceAtLevel(level)) + " chance"));
            case WOODCUTTING -> List.of(
                    yieldPassive("timber_yield"),
                    new PassiveSummary("sweep", Sweep.UNLOCK_LEVEL, level -> Sweep.logsAtLevel(level) + " logs"));
            case EXCAVATION -> List.of(
                    new PassiveSummary("treasure_hunter", 0,
                            level -> Numbers.percent(TreasureChances.strength(level)) + " rare-tier strength"),
                    new PassiveSummary("refined_finds", RefinedFinds.UNLOCK_LEVEL,
                            level -> Numbers.percent(RefinedFinds.secondFindChance(level)) + " second find, "
                                    + Numbers.percent(RefinedFinds.upgradeChance(level)) + " upgrade"));
            case HERBALISM -> List.of(
                    new PassiveSummary("reap", 0, level -> "right-click harvest"),
                    yieldPassive("abundance"),
                    new PassiveSummary("regrowth", Regrowth.UNLOCK_LEVEL,
                            level -> Numbers.percent(Regrowth.atLevel(level)) + " regrowth"));
            case SWORDSMANSHIP -> List.of(
                    new PassiveSummary("rupture", 0, level -> Numbers.percent(Rupture.chance(level)) + " chance, "
                            + Numbers.decimal(Rupture.mobTickDamage(level)) + " per tick"),
                    new PassiveSummary("stab", Stab.UNLOCK_LEVEL,
                            level -> "+" + Numbers.decimal(Stab.bonusDamage(level)) + " damage"));
        };
    }

    private static PassiveSummary yieldPassive(String id) {
        return new PassiveSummary(id, 0, level -> "+" + Numbers.decimal(LevelYield.yieldAtLevel(level)) + " Yield");
    }
}
