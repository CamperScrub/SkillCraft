package com.camperscrub.skillcraft.skill.excavation;

import com.camperscrub.skillcraft.config.Config;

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
    public static final String EXTENDED_DRILL = "extended_drill";
    public static final String MOMENTUM = "momentum";
    public static final String GROUND_POUND = "ground_pound";

    // Utility
    public static final String RICH_SOIL = "rich_soil";
    public static final String GLASSBLOWER = "glassblower";
    public static final String CLAY_COLLECTOR = "clay_collector";
    public static final String PATH_MAKER = "path_maker";
    public static final String FOSSIL_HUNTER = "fossil_hunter";

    // Numbers from config/skillcraft.json, read fresh each time so /skillcraft reload applies.

    public static double treasureSenseFind() {
        return Config.get().excavation.treasureSenseFindPerRank;
    }

    public static double keenEyeSecondFind() {
        return Config.get().excavation.keenEyeSecondFindPerRank;
    }

    public static double buriedRichesMultiplier() {
        return Config.get().excavation.buriedRichesMultiplier;
    }

    public static double hardenedShovelsSave() {
        return Config.get().excavation.hardenedShovelsSavePerRank;
    }

    public static double powerDigYield() {
        return Config.get().excavation.powerDigYieldPerRank;
    }

    public static double richSoilYield() {
        return Config.get().excavation.richSoilYieldPerRank;
    }

    public static int clayCollectorBalls() {
        return Config.get().excavation.clayCollectorBallsPerRank;
    }

    public static long momentumTicksPerBlock() {
        return Config.get().excavation.momentumTicksPerBlock;
    }

    public static long momentumMaxTicks() {
        return Config.get().excavation.momentumMaxTicks;
    }

    private ExcavationNodes() {
    }
}
