package com.camperscrub.skillcraft.skill.excavation;

/**
 * The ids of Excavation's tree nodes and capstones (see {@code SkillTrees.EXCAVATION}), and the
 * numbers the simpler ones use. The bigger perks keep their numbers in their own class.
 */
public final class ExcavationNodes {

    // Milestone track
    public static final String DOWSING = "dowsing";
    public static final String BURIED_RICHES = "buried_riches";
    public static final String WIDE_DIG = "wide_dig";

    // Archaeology
    public static final String TREASURE_SENSE = "treasure_sense";
    public static final String KEEN_EYE = "keen_eye";
    public static final String ARCHAEOLOGIST = "archaeologist";
    public static final String GOLD_DIGGER = "gold_digger";

    // Digging
    public static final String HARDENED_SHOVELS = "hardened_shovels";
    public static final String POWER_DIG = "power_dig";
    public static final String MOMENTUM = "momentum";
    public static final String GROUND_POUND = "ground_pound";

    // Utility
    public static final String RICH_SOIL = "rich_soil";
    public static final String GLASSBLOWER = "glassblower";
    public static final String CLAY_COLLECTOR = "clay_collector";
    public static final String PATH_MAKER = "path_maker";
    public static final String FOSSIL_HUNTER = "fossil_hunter";

    public static final double TREASURE_SENSE_FIND = 10;
    public static final double KEEN_EYE_SECOND_FIND = 0.05;
    public static final double BURIED_RICHES_MULTIPLIER = 2;
    public static final double HARDENED_SHOVELS_SAVE = 0.15;
    public static final double POWER_DIG_YIELD = 10;
    public static final double RICH_SOIL_YIELD = 10;
    public static final int CLAY_COLLECTOR_BALLS = 1;
    /** Momentum: +0.1 s per block, up to +10 s per activation. */
    public static final long MOMENTUM_TICKS_PER_BLOCK = 2;
    public static final long MOMENTUM_MAX_TICKS = 200;

    private ExcavationNodes() {
    }
}
