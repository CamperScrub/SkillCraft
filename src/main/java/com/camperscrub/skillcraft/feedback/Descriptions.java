package com.camperscrub.skillcraft.feedback;

import com.camperscrub.skillcraft.util.Ticks;
import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.config.SkillCraftConfig;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.skill.excavation.ExcavationNodes;
import com.camperscrub.skillcraft.skill.mining.MiningNodes;
import com.camperscrub.skillcraft.skill.swordsmanship.SwordsmanshipNodes;
import com.camperscrub.skillcraft.skill.woodcutting.WoodcuttingNodes;
import com.camperscrub.skillcraft.tree.SharedNodes;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * The numbers that go into node, capstone and ability descriptions, read from the config, so a
 * server that changes a value shows it in the skills screen too. The language file holds the
 * words with {@code %s} where each number goes, in the order these return them.
 */
public final class Descriptions {

    private static final DecimalFormat TWO_DECIMALS =
            new DecimalFormat("0.##", DecimalFormatSymbols.getInstance(Locale.ROOT));
    private static final Object[] NONE = {};

    private Descriptions() {
    }

    /** The arguments for {@code tree.skillcraft.<skill>.<id>.desc}. Empty for descriptions without numbers. */
    public static Object[] node(Skill skill, String id) {
        SkillCraftConfig c = Config.get();
        SkillCraftConfig.Abilities a = c.abilities;
        // Shared by every tree
        switch (id) {
            case MiningNodes.EXTENDED_BREAKER, WoodcuttingNodes.EXTENDED_FRENZY, ExcavationNodes.EXTENDED_DRILL,
                 SwordsmanshipNodes.EXTENDED_STRIKES -> {
                return args(a.extendedSecondsPerRank);
            }
            case SharedNodes.QUICK_RECOVERY -> {
                return args(percent(a.quickRecoveryPerRank));
            }
            case SharedNodes.MASTERY -> {
                return args(percent(1 - a.masteryCooldownMultiplier));
            }
            default -> {
            }
        }
        return switch (skill) {
            case MINING -> mining(c.mining, id);
            case WOODCUTTING -> woodcutting(c.woodcutting, id);
            case EXCAVATION -> excavation(c.excavation, id);
            case SWORDSMANSHIP -> swordsmanship(c.swordsmanship, id);
        };
    }

    /** The arguments for {@code skillcraft.screen.overview.ability_desc.<ability>}. */
    public static Object[] ability(String abilityId) {
        SkillCraftConfig.Abilities a = Config.get().abilities;
        return switch (abilityId) {
            case "super_breaker" -> args(a.oreSenseRadius);
            case "lumber_frenzy" -> args(percent(a.lumberFrenzyOrbChance));
            case "giga_drill_breaker" -> args(number(1 + a.gigaDrillTreasureFind / 100));
            default -> NONE;
        };
    }

    private static Object[] mining(SkillCraftConfig.Mining m, String id) {
        return switch (id) {
            case MiningNodes.VEIN_MINER -> args(m.veinMinerMaxOres);
            case MiningNodes.JACKPOT -> args(percent(m.jackpotChance), timesYield(m.jackpotYield));
            case MiningNodes.RICH_VEINS -> args(number(m.richVeinsYieldPerRank));
            case MiningNodes.GEM_SENSE -> args(number(m.gemSenseYieldPerRank));
            case MiningNodes.MAGNETISM -> args(number(m.magnetismRadius));
            case MiningNodes.HARDENED_PICKS -> args(percent(m.hardenedPicksSavePerRank));
            case MiningNodes.SWIFT_STRIKES -> args(percent(m.swiftStrikesSpeedPerRank));
            case MiningNodes.OVERDRIVE -> args(seconds(m.overdriveTicksPerOre), seconds(m.overdriveMaxTicks));
            case MiningNodes.DETONATE -> args(m.detonateRadius, number(m.detonateRange), m.detonateCooldownSeconds);
            case MiningNodes.DEEP_SENSE -> args(m.deepSenseBlocksPerRank);
            case MiningNodes.DEEPSLATE_RICHES -> args(number(m.deepslateRichesYieldPerRank));
            case MiningNodes.SPELUNKER -> args(percent(m.spelunkerXpPerRank));
            case MiningNodes.DEEP_DWELLER -> args(number(m.deepDwellerBelowY), percent(1.0 / m.deepDwellerEveryTicks));
            default -> NONE;
        };
    }

    private static Object[] woodcutting(SkillCraftConfig.Woodcutting w, String id) {
        return switch (id) {
            case WoodcuttingNodes.TIMBER -> args(number(w.timberYield));
            case WoodcuttingNodes.FOREST_WALKER -> args(w.forestWalkerReach);
            case WoodcuttingNodes.BOUNTIFUL_LOGS -> args(number(w.bountifulLogsYieldPerRank));
            case WoodcuttingNodes.GOLDEN_HARVEST -> args(percent(w.goldenHarvestAppleChancePerRank),
                    percent(w.goldenHarvestGoldenAppleChancePerRank));
            case WoodcuttingNodes.ORCHARDIST, WoodcuttingNodes.FORAGER -> args(w.leafBonusExtraRolls + 1);
            case WoodcuttingNodes.HARDENED_AXES -> args(percent(w.hardenedAxesSavePerRank));
            case WoodcuttingNodes.SHARP_AXES -> args(percent(w.sharpAxesSpeedPerRank));
            case WoodcuttingNodes.WIDER_SWEEP -> args(w.widerSweepLogsPerRank);
            case WoodcuttingNodes.MOMENTUM -> args(seconds(w.momentumTicksPerLog), seconds(w.momentumMaxTicks));
            case WoodcuttingNodes.HURL -> args(number(w.hurlRange), w.hurlCooldownSeconds);
            case WoodcuttingNodes.GREEN_THUMB -> args(w.greenThumbRadius, percent(w.greenThumbFasterPerRank));
            case WoodcuttingNodes.SAWMILL -> args(w.sawmillPlanksPerLog);
            default -> NONE;
        };
    }

    private static Object[] excavation(SkillCraftConfig.Excavation e, String id) {
        return switch (id) {
            case ExcavationNodes.DOWSING -> args(e.dowsingRadius);
            case ExcavationNodes.BURIED_RICHES -> args(timesWord(e.buriedRichesMultiplier));
            case ExcavationNodes.TREASURE_SENSE -> args(number(e.treasureSenseFindPerRank));
            case ExcavationNodes.KEEN_EYE -> args(percent(e.keenEyeSecondFindPerRank));
            case ExcavationNodes.GOLD_DIGGER, ExcavationNodes.FOSSIL_HUNTER -> args(percent(e.treasureSwapChance));
            case ExcavationNodes.HARDENED_SHOVELS -> args(percent(e.hardenedShovelsSavePerRank));
            case ExcavationNodes.POWER_DIG -> args(number(e.powerDigYieldPerRank));
            case ExcavationNodes.MOMENTUM -> args(seconds(e.momentumTicksPerBlock), seconds(e.momentumMaxTicks));
            case ExcavationNodes.GROUND_POUND -> args(e.groundPoundWidth, e.groundPoundDepth, number(e.groundPoundRange),
                    e.groundPoundCooldownSeconds);
            case ExcavationNodes.RICH_SOIL -> args(number(e.richSoilYieldPerRank));
            case ExcavationNodes.CLAY_COLLECTOR -> args(e.clayCollectorBallsPerRank);
            default -> NONE;
        };
    }

    private static Object[] swordsmanship(SkillCraftConfig.Swordsmanship s, String id) {
        return switch (id) {
            case SwordsmanshipNodes.CRIPPLING_CUTS -> args(percent(s.cripplingCutsSlow));
            case SwordsmanshipNodes.BLADE_DANCER -> args(ordinal(s.bladeDancerEvery), number(s.bladeDancerCrit));
            case SwordsmanshipNodes.EXSANGUINATE -> args(percent(s.exsanguinateHealth));
            case SwordsmanshipNodes.DEEP_CUTS -> args(percent(s.deepCutsChancePerRank));
            case SwordsmanshipNodes.OPEN_WOUNDS -> args(percent(s.openWoundsDamagePerRank));
            case SwordsmanshipNodes.LINGERING_WOUNDS -> args(percent(s.lingeringWoundsLonger));
            case SwordsmanshipNodes.THIN_BLOOD -> args(percent(s.thinBloodDamage));
            case SwordsmanshipNodes.HARDENED_BLADES -> args(percent(s.hardenedBladesSavePerRank));
            case SwordsmanshipNodes.KEEN_EDGE -> args(percent(s.keenEdgeCritPerRank));
            case SwordsmanshipNodes.SWIFT_BLADE -> args(percent(s.swiftBladeSpeedPerRank));
            case SwordsmanshipNodes.EXECUTIONER -> args(percent(s.executionerDamagePerRank), percent(s.executionerHealth));
            case SwordsmanshipNodes.RIPOSTE -> args(percent(s.riposteDamage), s.riposteWindowSeconds);
            case SwordsmanshipNodes.LUNGE -> args(number(s.lungeDamage), percent(s.lungeHealth));
            case SwordsmanshipNodes.WIDE_SPREAD -> args(s.wideSpreadTargetsPerRank, number(s.wideSpreadReachPerRank));
            case SwordsmanshipNodes.BLOODRUSH -> args(seconds(s.bloodrushTicksPerHit), seconds(s.bloodrushMaxTicks));
            case SwordsmanshipNodes.WHIRLWIND -> args(number(s.whirlwindRadius), s.whirlwindCooldownSeconds);
            default -> NONE;
        };
    }

    private static Object[] args(Object... values) {
        return values;
    }

    /** Up to two decimal places, no trailing zeros: 0.25 → "0.25", 2.0 → "2". */
    static String number(double value) {
        return TWO_DECIMALS.format(value);
    }

    static String percent(double fraction) {
        return number(fraction * 100) + "%";
    }

    static String seconds(long ticks) {
        return number(Ticks.toSeconds(ticks));
    }

    /** Jackpot's Yield as how many of the drop you get: 200 → "triple". */
    static String timesYield(double yield) {
        return timesWord(1 + yield / 100);
    }

    /** 2 → "doubled"/"double" style words are awkward to reuse, so: 2 → "2×", 3 → "3×". */
    static String timesWord(double times) {
        return number(times) + "×";
    }

    /** 3 → "third", other numbers as "4th"; for "every third hit". */
    static String ordinal(int n) {
        return switch (n) {
            case 1 -> "1st";
            case 2 -> "second";
            case 3 -> "third";
            case 4 -> "fourth";
            case 5 -> "fifth";
            default -> n + "th";
        };
    }
}
