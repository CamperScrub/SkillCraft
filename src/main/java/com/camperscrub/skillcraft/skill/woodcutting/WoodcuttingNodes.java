package com.camperscrub.skillcraft.skill.woodcutting;

import com.camperscrub.skillcraft.config.Config;

/**
 * The ids of Woodcutting's tree nodes and capstones (see {@code SkillTrees.WOODCUTTING}), and the
 * numbers the simpler ones use. The bigger perks keep their numbers in their own class.
 */
public final class WoodcuttingNodes {

    // Milestone track
    public static final String LEAF_FALL = "leaf_fall";
    public static final String TIMBER = "timber";
    public static final String FOREST_WALKER = "forest_walker";

    // Lumberjack
    public static final String BOUNTIFUL_LOGS = "bountiful_logs";
    public static final String REPLANTER = "replanter";
    public static final String GOLDEN_HARVEST = "golden_harvest";
    public static final String ORCHARDIST = "orchardist";
    public static final String FORAGER = "forager";

    // Frenzy
    public static final String HARDENED_AXES = "hardened_axes";
    public static final String SHARP_AXES = "sharp_axes";
    public static final String EXTENDED_FRENZY = "extended_frenzy";
    public static final String WIDER_SWEEP = "wider_sweep";
    public static final String MOMENTUM = "momentum";
    public static final String HURL = "hurl";

    // Forester
    public static final String GREEN_THUMB = "green_thumb";
    public static final String MUSHROOM_LOGGER = "mushroom_logger";
    public static final String SAWMILL = "sawmill";

    // Numbers from config/skillcraft.json, read fresh each time so /skillcraft reload applies.

    public static double bountifulLogsYield() {
        return Config.get().woodcutting.bountifulLogsYieldPerRank;
    }

    public static double timberYield() {
        return Config.get().woodcutting.timberYield;
    }

    public static double hardenedAxesSave() {
        return Config.get().woodcutting.hardenedAxesSavePerRank;
    }

    public static double sharpAxesSpeed() {
        return Config.get().woodcutting.sharpAxesSpeedPerRank;
    }

    public static int widerSweepLogs() {
        return Config.get().woodcutting.widerSweepLogsPerRank;
    }

    public static int forestWalkerReach() {
        return Config.get().woodcutting.forestWalkerReach;
    }

    public static long momentumTicksPerLog() {
        return Config.get().woodcutting.momentumTicksPerLog;
    }

    public static long momentumMaxTicks() {
        return Config.get().woodcutting.momentumMaxTicks;
    }

    private WoodcuttingNodes() {
    }
}
