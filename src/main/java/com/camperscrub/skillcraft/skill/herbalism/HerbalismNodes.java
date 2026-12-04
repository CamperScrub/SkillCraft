package com.camperscrub.skillcraft.skill.herbalism;

import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.skill.NodeRef;
import com.camperscrub.skillcraft.skill.SharedNodes;
import com.camperscrub.skillcraft.skill.Skill;

/**
 * Herbalism's tree nodes and capstones (see {@code SkillTrees.HERBALISM}), and the numbers the
 * simpler ones use. Node ids are saved in worlds, so never rename one after release.
 */
public final class HerbalismNodes {

    // Milestone track (Mastery, at level 1000, is the same in every tree)
    public static final NodeRef GREEN_FINGERS = node("green_fingers");
    public static final NodeRef BUMPER_CROP = node("bumper_crop");
    public static final NodeRef STEADY_PULSE = node("steady_pulse");
    public static final NodeRef MASTERY = SharedNodes.mastery(Skill.HERBALISM);

    // Harvester
    public static final NodeRef PLUMP_CROPS = node("plump_crops");
    public static final NodeRef MULCHER = node("mulcher");
    public static final NodeRef CROSS_POLLINATION = node("cross_pollination");
    public static final NodeRef ROOT_FARMER = node("root_farmer");
    public static final NodeRef GOURD_FARMER = node("gourd_farmer");

    // Surge
    public static final NodeRef WIDE_TILL = node("wide_till");
    public static final NodeRef SUNLIT_SURGE = node("sunlit_surge");
    public static final NodeRef EXTENDED_SURGE = node("extended_surge");
    public static final NodeRef QUICK_RECOVERY = SharedNodes.quickRecovery(Skill.HERBALISM);
    public static final NodeRef WIDER_STROKES = node("wider_strokes");
    public static final NodeRef HARVEST_RUSH = node("harvest_rush");
    public static final NodeRef WIDE_REAP = node("wide_reap");

    // Grower
    public static final NodeRef LIGHT_STEP = node("light_step");
    public static final NodeRef THRIFTY_FERTILIZER = node("thrifty_fertilizer");
    public static final NodeRef GATHERERS_POUCH = node("gatherers_pouch");

    private HerbalismNodes() {
    }

    // Numbers from config/skillcraft.json, read fresh each time so /skillcraft reload applies.

    public static double plumpCropsYield() {
        return Config.get().herbalism.plumpCropsYieldPerRank;
    }

    public static double farmerYield() {
        return Config.get().herbalism.rootGourdFarmerYield;
    }

    public static double crossPollinationChance(int rank) {
        return rank * Config.get().herbalism.crossPollinationChancePerRank;
    }

    public static int seedsPerBoneMeal() {
        return Config.get().herbalism.mulcherSeedsPerBoneMeal;
    }

    public static double bumperCropChance() {
        return Config.get().herbalism.bumperCropChance;
    }

    public static double bumperCropYield() {
        return Config.get().herbalism.bumperCropYield;
    }

    public static long harvestRushTicksPerCrop() {
        return Config.get().herbalism.harvestRushTicksPerCrop;
    }

    public static long harvestRushMaxTicks() {
        return Config.get().herbalism.harvestRushMaxTicks;
    }

    /** Blocks around a harvested crop that Wide Reap takes (and Broad Strokes before Wider Strokes). */
    public static int patchRadius(int widerStrokesRanks) {
        var herbalism = Config.get().herbalism;
        return herbalism.patchRadius + widerStrokesRanks * herbalism.widerStrokesRadiusPerRank;
    }

    public static int wideTillRadius(int rank) {
        return rank * Config.get().herbalism.wideTillRadiusPerRank;
    }

    /** How far the growth pulse reaches with {@code sunlitRanks} ranks of Sunlit Surge. */
    public static int pulseRadius(int sunlitRanks) {
        var herbalism = Config.get().herbalism;
        return herbalism.growthPulseRadius + sunlitRanks * herbalism.sunlitSurgeRadiusPerRank;
    }

    private static NodeRef node(String id) {
        return new NodeRef(Skill.HERBALISM, id);
    }
}
