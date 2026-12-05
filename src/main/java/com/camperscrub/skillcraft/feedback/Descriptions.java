package com.camperscrub.skillcraft.feedback;

import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.config.SkillCraftConfig;
import com.camperscrub.skillcraft.skill.NodeRef;
import com.camperscrub.skillcraft.skill.SharedNodes;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.skill.excavation.ExcavationNodes;
import com.camperscrub.skillcraft.skill.herbalism.HerbalismNodes;
import com.camperscrub.skillcraft.skill.mining.MiningNodes;
import com.camperscrub.skillcraft.skill.swordsmanship.SwordsmanshipNodes;
import com.camperscrub.skillcraft.skill.woodcutting.WoodcuttingNodes;
import com.camperscrub.skillcraft.util.Ticks;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * The numbers that go into node, capstone and ability descriptions, read from the config, so a
 * server that changes a value shows it in the skills screen too. The language file holds the
 * words with {@code %s} where each number goes, in the order these return them.
 */
public final class Descriptions {

    private static final Object[] NONE = {};

    /** Each node with numbers in its description, and how to read them from the config. */
    private static final Map<NodeRef, Function<SkillCraftConfig, Object[]>> NODES = nodeTable();

    private Descriptions() {
    }

    /** The arguments for {@code node}'s description key. Empty for descriptions without numbers. */
    public static Object[] node(NodeRef node) {
        Function<SkillCraftConfig, Object[]> args = NODES.get(node);
        return args == null ? NONE : args.apply(Config.get());
    }

    /** The arguments for {@code skillcraft.screen.overview.ability_desc.<ability>}. */
    public static Object[] ability(String abilityId) {
        SkillCraftConfig.Abilities a = Config.get().abilities;
        return switch (abilityId) {
            case "super_breaker" -> args(a.oreSenseRadius);
            case "lumber_frenzy" -> args(percent(a.lumberFrenzyOrbChance));
            case "giga_drill_breaker" -> args(number(1 + a.gigaDrillTreasureFind / 100));
            case "verdant_surge" -> args(percent(Config.get().herbalism.growthPulseChance),
                    Config.get().herbalism.growthPulseRadius);
            default -> NONE;
        };
    }

    private static Map<NodeRef, Function<SkillCraftConfig, Object[]>> nodeTable() {
        Table t = new Table();

        // Shared by every tree
        for (NodeRef extended : new NodeRef[]{MiningNodes.EXTENDED_BREAKER, WoodcuttingNodes.EXTENDED_FRENZY,
                ExcavationNodes.EXTENDED_DRILL, HerbalismNodes.EXTENDED_SURGE, SwordsmanshipNodes.EXTENDED_STRIKES}) {
            t.abilities(extended, a -> args(a.extendedSecondsPerRank));
        }
        for (Skill skill : Skill.values()) {
            t.abilities(SharedNodes.quickRecovery(skill), a -> args(percent(a.quickRecoveryPerRank)));
            t.abilities(SharedNodes.mastery(skill), a -> args(percent(1 - a.masteryCooldownMultiplier)));
        }

        t.mining(MiningNodes.WIDER_REACH, m -> args(m.ultimineBlocksPerRank, m.ultimineBaseBlocks));
        t.mining(MiningNodes.MOTHERLODE, m -> args(percent(m.motherlodeChanceStart), percent(m.motherlodeChanceEnd)));
        t.mining(MiningNodes.JACKPOT, m -> args(percent(m.jackpotChance), timesYield(m.jackpotYield)));
        t.mining(MiningNodes.RICH_VEINS, m -> args(number(m.richVeinsYieldPerRank)));
        t.mining(MiningNodes.GEM_SENSE, m -> args(number(m.gemSenseYieldPerRank)));
        t.mining(MiningNodes.MAGNETISM, m -> args(number(m.magnetismRadius)));
        t.mining(MiningNodes.HARDENED_PICKS, m -> args(percent(m.hardenedPicksSavePerRank)));
        t.mining(MiningNodes.SWIFT_STRIKES, m -> args(percent(m.swiftStrikesSpeedPerRank)));
        t.mining(MiningNodes.OVERDRIVE, m -> args(seconds(m.overdriveTicksPerOre), seconds(m.overdriveMaxTicks)));
        t.mining(MiningNodes.DETONATE, m -> args(m.detonateRadius, number(m.detonateRange), m.detonateCooldownSeconds));
        t.mining(MiningNodes.DEEP_SENSE, m -> args(m.deepSenseBlocksPerRank));
        t.mining(MiningNodes.DEEPSLATE_RICHES, m -> args(number(m.deepslateRichesYieldPerRank)));
        t.mining(MiningNodes.SPELUNKER, m -> args(percent(m.spelunkerXpPerRank)));
        t.mining(MiningNodes.DEEP_DWELLER,
                m -> args(number(m.deepDwellerBelowY), percent(1.0 / m.deepDwellerEveryTicks)));

        t.woodcutting(WoodcuttingNodes.HEARTWOOD, w -> args(percent(w.heartwoodChanceStart), percent(w.heartwoodChanceEnd)));
        t.woodcutting(WoodcuttingNodes.TIMBER, w -> args(number(w.timberYield)));
        t.woodcutting(WoodcuttingNodes.FOREST_WALKER, w -> args(w.forestWalkerReach));
        t.woodcutting(WoodcuttingNodes.BOUNTIFUL_LOGS, w -> args(number(w.bountifulLogsYieldPerRank)));
        t.woodcutting(WoodcuttingNodes.GOLDEN_HARVEST, w -> args(percent(w.goldenHarvestAppleChancePerRank),
                percent(w.goldenHarvestGoldenAppleChancePerRank)));
        t.woodcutting(WoodcuttingNodes.ORCHARDIST, w -> args(w.leafBonusExtraRolls + 1));
        t.woodcutting(WoodcuttingNodes.FORAGER, w -> args(w.leafBonusExtraRolls + 1));
        t.woodcutting(WoodcuttingNodes.HARDENED_AXES, w -> args(percent(w.hardenedAxesSavePerRank)));
        t.woodcutting(WoodcuttingNodes.SHARP_AXES, w -> args(percent(w.sharpAxesSpeedPerRank)));
        t.woodcutting(WoodcuttingNodes.WIDER_SWEEP, w -> args(w.widerSweepLogsPerRank));
        t.woodcutting(WoodcuttingNodes.MOMENTUM,
                w -> args(seconds(w.momentumTicksPerLog), seconds(w.momentumMaxTicks)));
        t.woodcutting(WoodcuttingNodes.HURL, w -> args(number(w.hurlRange), w.hurlCooldownSeconds));
        t.woodcutting(WoodcuttingNodes.GREEN_THUMB, w -> args(w.greenThumbRadius, percent(w.greenThumbFasterPerRank)));
        t.woodcutting(WoodcuttingNodes.SAWMILL, w -> args(w.sawmillPlanksPerLog));

        t.excavation(ExcavationNodes.DOWSING, e -> args(e.dowsingRadius));
        t.excavation(ExcavationNodes.BURIED_RICHES, e -> args(timesWord(e.buriedRichesMultiplier)));
        t.excavation(ExcavationNodes.TREASURE_SENSE, e -> args(number(e.treasureSenseFindPerRank)));
        t.excavation(ExcavationNodes.KEEN_EYE, e -> args(percent(e.keenEyeSecondFindPerRank)));
        t.excavation(ExcavationNodes.GOLD_DIGGER, e -> args(percent(e.treasureSwapChance)));
        t.excavation(ExcavationNodes.FOSSIL_HUNTER, e -> args(percent(e.treasureSwapChance)));
        t.excavation(ExcavationNodes.HARDENED_SHOVELS, e -> args(percent(e.hardenedShovelsSavePerRank)));
        t.excavation(ExcavationNodes.POWER_DIG, e -> args(number(e.powerDigYieldPerRank)));
        t.excavation(ExcavationNodes.MOMENTUM,
                e -> args(seconds(e.momentumTicksPerBlock), seconds(e.momentumMaxTicks)));
        t.excavation(ExcavationNodes.GROUND_POUND, e -> args(e.groundPoundWidth, e.groundPoundDepth,
                number(e.groundPoundRange), e.groundPoundCooldownSeconds));
        t.excavation(ExcavationNodes.RICH_SOIL, e -> args(number(e.richSoilYieldPerRank)));
        t.excavation(ExcavationNodes.CLAY_COLLECTOR, e -> args(e.clayCollectorBallsPerRank));

        t.herbalism(HerbalismNodes.BUMPER_CROP, h -> args(percent(h.bumperCropChance), timesYield(h.bumperCropYield)));
        t.herbalism(HerbalismNodes.PLUMP_CROPS, h -> args(number(h.plumpCropsYieldPerRank)));
        t.herbalism(HerbalismNodes.MULCHER, h -> args(h.mulcherSeedsPerBoneMeal));
        t.herbalism(HerbalismNodes.CROSS_POLLINATION, h -> args(percent(h.crossPollinationChancePerRank)));
        t.herbalism(HerbalismNodes.ROOT_FARMER, h -> args(number(h.rootGourdFarmerYield)));
        t.herbalism(HerbalismNodes.GOURD_FARMER, h -> args(number(h.rootGourdFarmerYield)));
        t.herbalism(HerbalismNodes.WIDE_TILL, h -> args(h.wideTillRadiusPerRank));
        t.herbalism(HerbalismNodes.SUNLIT_SURGE, h -> args(h.sunlitSurgeRadiusPerRank, h.growthPulseRadius));
        t.herbalism(HerbalismNodes.WIDER_STROKES, h -> args(h.widerStrokesRadiusPerRank));
        t.herbalism(HerbalismNodes.HARVEST_RUSH,
                h -> args(seconds(h.harvestRushTicksPerCrop), seconds(h.harvestRushMaxTicks)));
        t.herbalism(HerbalismNodes.THRIFTY_FERTILIZER, h -> args(percent(h.thriftyFertilizerChance)));

        t.swordsmanship(SwordsmanshipNodes.CRIPPLING_CUTS, s -> args(percent(s.cripplingCutsSlow)));
        t.swordsmanship(SwordsmanshipNodes.BLADE_DANCER,
                s -> args(ordinal(s.bladeDancerEvery), number(s.bladeDancerCrit)));
        t.swordsmanship(SwordsmanshipNodes.EXSANGUINATE, s -> args(percent(s.exsanguinateHealth)));
        t.swordsmanship(SwordsmanshipNodes.DEEP_CUTS, s -> args(percent(s.deepCutsChancePerRank)));
        t.swordsmanship(SwordsmanshipNodes.OPEN_WOUNDS, s -> args(percent(s.openWoundsDamagePerRank)));
        t.swordsmanship(SwordsmanshipNodes.LINGERING_WOUNDS, s -> args(percent(s.lingeringWoundsLonger)));
        t.swordsmanship(SwordsmanshipNodes.THIN_BLOOD, s -> args(percent(s.thinBloodDamage)));
        t.swordsmanship(SwordsmanshipNodes.HARDENED_BLADES, s -> args(percent(s.hardenedBladesSavePerRank)));
        t.swordsmanship(SwordsmanshipNodes.KEEN_EDGE, s -> args(percent(s.keenEdgeCritPerRank)));
        t.swordsmanship(SwordsmanshipNodes.SWIFT_BLADE, s -> args(percent(s.swiftBladeSpeedPerRank)));
        t.swordsmanship(SwordsmanshipNodes.EXECUTIONER,
                s -> args(percent(s.executionerDamagePerRank), percent(s.executionerHealth)));
        t.swordsmanship(SwordsmanshipNodes.RIPOSTE, s -> args(percent(s.riposteDamage), s.riposteWindowSeconds));
        t.swordsmanship(SwordsmanshipNodes.LUNGE, s -> args(number(s.lungeDamage), percent(s.lungeHealth)));
        t.swordsmanship(SwordsmanshipNodes.WIDE_SPREAD,
                s -> args(s.wideSpreadTargetsPerRank, number(s.wideSpreadReachPerRank)));
        t.swordsmanship(SwordsmanshipNodes.BLOODRUSH,
                s -> args(seconds(s.bloodrushTicksPerHit), seconds(s.bloodrushMaxTicks)));
        t.swordsmanship(SwordsmanshipNodes.WHIRLWIND, s -> args(number(s.whirlwindRadius), s.whirlwindCooldownSeconds));

        return t.entries();
    }

    /**
     * Collects {@link #NODES}, reading each skill's part of the config. Refuses a node listed
     * twice or under another skill, so a copy-paste slip fails as soon as the class loads.
     */
    private static final class Table {

        private final Map<NodeRef, Function<SkillCraftConfig, Object[]>> entries = new HashMap<>();

        void abilities(NodeRef node, Function<SkillCraftConfig.Abilities, Object[]> args) {
            put(node, c -> args.apply(c.abilities));
        }

        void mining(NodeRef node, Function<SkillCraftConfig.Mining, Object[]> args) {
            put(node.requireIn(Skill.MINING), c -> args.apply(c.mining));
        }

        void woodcutting(NodeRef node, Function<SkillCraftConfig.Woodcutting, Object[]> args) {
            put(node.requireIn(Skill.WOODCUTTING), c -> args.apply(c.woodcutting));
        }

        void excavation(NodeRef node, Function<SkillCraftConfig.Excavation, Object[]> args) {
            put(node.requireIn(Skill.EXCAVATION), c -> args.apply(c.excavation));
        }

        void herbalism(NodeRef node, Function<SkillCraftConfig.Herbalism, Object[]> args) {
            put(node.requireIn(Skill.HERBALISM), c -> args.apply(c.herbalism));
        }

        void swordsmanship(NodeRef node, Function<SkillCraftConfig.Swordsmanship, Object[]> args) {
            put(node.requireIn(Skill.SWORDSMANSHIP), c -> args.apply(c.swordsmanship));
        }

        private void put(NodeRef node, Function<SkillCraftConfig, Object[]> args) {
            if (entries.putIfAbsent(node, args) != null) {
                throw new IllegalStateException("Description listed twice: " + node);
            }
        }

        Map<NodeRef, Function<SkillCraftConfig, Object[]>> entries() {
            return Map.copyOf(entries);
        }
    }

    private static Object[] args(Object... values) {
        return values;
    }

    /** Up to two decimal places, no trailing zeros: 0.25 → "0.25", 2.0 → "2". */
    private static String number(double value) {
        return Numbers.precise(value);
    }

    private static String percent(double fraction) {
        return Numbers.precisePercent(fraction);
    }

    private static String seconds(long ticks) {
        return number(Ticks.toSeconds(ticks));
    }

    /** Jackpot's Yield as how many of the drop you get: 200 → "triple". */
    private static String timesYield(double yield) {
        return timesWord(1 + yield / 100);
    }

    /** 2 → "doubled"/"double" style words are awkward to reuse, so: 2 → "2×", 3 → "3×". */
    private static String timesWord(double times) {
        return number(times) + "×";
    }

    /** 3 → "third", other numbers as "4th"; for "every third hit". */
    private static String ordinal(int n) {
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
