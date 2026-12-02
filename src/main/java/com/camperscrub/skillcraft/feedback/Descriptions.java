package com.camperscrub.skillcraft.feedback;

import com.camperscrub.skillcraft.ability.AbilityTimings;
import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.config.SkillCraftConfig;
import com.camperscrub.skillcraft.skill.Skill;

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
            case "extended_breaker", "extended_frenzy", "extended_drill", "extended_strikes" -> {
                return args(a.extendedSecondsPerRank);
            }
            case "quick_recovery" -> {
                return args(percent(a.quickRecoveryPerRank));
            }
            case "mastery" -> {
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
            case "vein_miner" -> args(m.veinMinerMaxOres);
            case "jackpot" -> args(percent(m.jackpotChance), timesYield(m.jackpotYield));
            case "rich_veins" -> args(number(m.richVeinsYieldPerRank));
            case "gem_sense" -> args(number(m.gemSenseYieldPerRank));
            case "magnetism" -> args(number(m.magnetismRadius));
            case "hardened_picks" -> args(percent(m.hardenedPicksSavePerRank));
            case "swift_strikes" -> args(percent(m.swiftStrikesSpeedPerRank));
            case "overdrive" -> args(seconds(m.overdriveTicksPerOre), seconds(m.overdriveMaxTicks));
            case "detonate" -> args(m.detonateRadius, number(m.detonateRange), m.detonateCooldownSeconds);
            case "deep_sense" -> args(m.deepSenseBlocksPerRank);
            case "deepslate_riches" -> args(number(m.deepslateRichesYieldPerRank));
            case "spelunker" -> args(percent(m.spelunkerXpPerRank));
            case "deep_dweller" -> args(number(m.deepDwellerBelowY), percent(1.0 / m.deepDwellerEveryTicks));
            default -> NONE;
        };
    }

    private static Object[] woodcutting(SkillCraftConfig.Woodcutting w, String id) {
        return switch (id) {
            case "timber" -> args(number(w.timberYield));
            case "forest_walker" -> args(w.forestWalkerReach);
            case "bountiful_logs" -> args(number(w.bountifulLogsYieldPerRank));
            case "golden_harvest" -> args(percent(w.goldenHarvestAppleChancePerRank),
                    percent(w.goldenHarvestGoldenAppleChancePerRank));
            case "orchardist", "forager" -> args(w.leafBonusExtraRolls + 1);
            case "hardened_axes" -> args(percent(w.hardenedAxesSavePerRank));
            case "sharp_axes" -> args(percent(w.sharpAxesSpeedPerRank));
            case "wider_sweep" -> args(w.widerSweepLogsPerRank);
            case "momentum" -> args(seconds(w.momentumTicksPerLog), seconds(w.momentumMaxTicks));
            case "hurl" -> args(number(w.hurlRange), w.hurlCooldownSeconds);
            case "green_thumb" -> args(w.greenThumbRadius, percent(w.greenThumbFasterPerRank));
            case "sawmill" -> args(w.sawmillPlanksPerLog);
            default -> NONE;
        };
    }

    private static Object[] excavation(SkillCraftConfig.Excavation e, String id) {
        return switch (id) {
            case "dowsing" -> args(e.dowsingRadius);
            case "buried_riches" -> args(timesWord(e.buriedRichesMultiplier));
            case "treasure_sense" -> args(number(e.treasureSenseFindPerRank));
            case "keen_eye" -> args(percent(e.keenEyeSecondFindPerRank));
            case "gold_digger", "fossil_hunter" -> args(percent(e.treasureSwapChance));
            case "hardened_shovels" -> args(percent(e.hardenedShovelsSavePerRank));
            case "power_dig" -> args(number(e.powerDigYieldPerRank));
            case "momentum" -> args(seconds(e.momentumTicksPerBlock), seconds(e.momentumMaxTicks));
            case "ground_pound" -> args(e.groundPoundRadius, e.groundPoundDepth, number(e.groundPoundRange),
                    e.groundPoundCooldownSeconds);
            case "rich_soil" -> args(number(e.richSoilYieldPerRank));
            case "clay_collector" -> args(e.clayCollectorBallsPerRank);
            default -> NONE;
        };
    }

    private static Object[] swordsmanship(SkillCraftConfig.Swordsmanship s, String id) {
        return switch (id) {
            case "crippling_cuts" -> args(percent(s.cripplingCutsSlow));
            case "blade_dancer" -> args(ordinal(s.bladeDancerEvery), number(s.bladeDancerCrit));
            case "exsanguinate" -> args(percent(s.exsanguinateHealth));
            case "deep_cuts" -> args(percent(s.deepCutsChancePerRank));
            case "open_wounds" -> args(percent(s.openWoundsDamagePerRank));
            case "lingering_wounds" -> args(percent(s.lingeringWoundsLonger));
            case "thin_blood" -> args(percent(s.thinBloodDamage));
            case "hardened_blades" -> args(percent(s.hardenedBladesSavePerRank));
            case "keen_edge" -> args(percent(s.keenEdgeCritPerRank));
            case "swift_blade" -> args(percent(s.swiftBladeSpeedPerRank));
            case "executioner" -> args(percent(s.executionerDamagePerRank), percent(s.executionerHealth));
            case "riposte" -> args(percent(s.riposteDamage), s.riposteWindowSeconds);
            case "lunge" -> args(number(s.lungeDamage), percent(s.lungeHealth));
            case "wide_spread" -> args(s.wideSpreadTargetsPerRank, number(s.wideSpreadReachPerRank));
            case "bloodrush" -> args(seconds(s.bloodrushTicksPerHit), seconds(s.bloodrushMaxTicks));
            case "whirlwind" -> args(number(s.whirlwindRadius), s.whirlwindCooldownSeconds);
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
        return number((double) ticks / AbilityTimings.TICKS_PER_SECOND);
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
