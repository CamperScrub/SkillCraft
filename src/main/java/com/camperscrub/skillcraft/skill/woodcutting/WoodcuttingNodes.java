package com.camperscrub.skillcraft.skill.woodcutting;

import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.skill.NodeRef;
import com.camperscrub.skillcraft.skill.SharedNodes;
import com.camperscrub.skillcraft.skill.Skill;

/**
 * Woodcutting's tree nodes and capstones (see {@code SkillTrees.WOODCUTTING}), and the
 * numbers the simpler ones use. The bigger perks keep their numbers in their own class.
 */
public final class WoodcuttingNodes {

    // Milestone track (Mastery, at level 1000, is the same in every tree)
    public static final NodeRef LEAF_FALL = node("leaf_fall");
    public static final NodeRef TIMBER = node("timber");
    public static final NodeRef FOREST_WALKER = node("forest_walker");
    public static final NodeRef MASTERY = SharedNodes.mastery(Skill.WOODCUTTING);

    // Lumberjack
    public static final NodeRef BOUNTIFUL_LOGS = node("bountiful_logs");
    public static final NodeRef REPLANTER = node("replanter");
    public static final NodeRef GOLDEN_HARVEST = node("golden_harvest");
    public static final NodeRef ORCHARDIST = node("orchardist");
    public static final NodeRef FORAGER = node("forager");

    // Frenzy
    public static final NodeRef HARDENED_AXES = node("hardened_axes");
    public static final NodeRef SHARP_AXES = node("sharp_axes");
    public static final NodeRef EXTENDED_FRENZY = node("extended_frenzy");
    public static final NodeRef QUICK_RECOVERY = SharedNodes.quickRecovery(Skill.WOODCUTTING);
    public static final NodeRef WIDER_SWEEP = node("wider_sweep");
    public static final NodeRef MOMENTUM = node("momentum");
    public static final NodeRef HURL = node("hurl");

    // Forester
    public static final NodeRef GREEN_THUMB = node("green_thumb");
    public static final NodeRef MUSHROOM_LOGGER = node("mushroom_logger");
    public static final NodeRef SAWMILL = node("sawmill");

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

    private static NodeRef node(String id) {
        return new NodeRef(Skill.WOODCUTTING, id);
    }
}
