package com.camperscrub.skillcraft.skill.woodcutting;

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
    public static final String WIDER_SWEEP = "wider_sweep";
    public static final String MOMENTUM = "momentum";
    public static final String HURL = "hurl";

    // Forester
    public static final String GREEN_THUMB = "green_thumb";
    public static final String MUSHROOM_LOGGER = "mushroom_logger";
    public static final String SAWMILL = "sawmill";

    public static final double BOUNTIFUL_LOGS_YIELD = 5;
    public static final double TIMBER_YIELD = 50;
    public static final double HARDENED_AXES_SAVE = 0.15;
    public static final float SHARP_AXES_SPEED = 0.05f;
    public static final int WIDER_SWEEP_LOGS = 10;
    /** How far Forest Walker looks for the next tree, from any log of the one just felled. */
    public static final int FOREST_WALKER_REACH = 5;
    /** Momentum: +0.25 s per log, up to +10 s per activation. */
    public static final long MOMENTUM_TICKS_PER_LOG = 5;
    public static final long MOMENTUM_MAX_TICKS = 200;

    private WoodcuttingNodes() {
    }
}
