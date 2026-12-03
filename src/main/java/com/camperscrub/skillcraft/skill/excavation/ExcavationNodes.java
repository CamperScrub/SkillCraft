package com.camperscrub.skillcraft.skill.excavation;

import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.skill.NodeRef;
import com.camperscrub.skillcraft.skill.SharedNodes;
import com.camperscrub.skillcraft.skill.Skill;

/**
 * Excavation's tree nodes and capstones (see {@code SkillTrees.EXCAVATION}), and the
 * numbers the simpler ones use. The bigger perks keep their numbers in their own class.
 */
public final class ExcavationNodes {

    // Milestone track (Mastery, at level 1000, is the same in every tree)
    public static final NodeRef DOWSING = node("dowsing");
    public static final NodeRef BURIED_RICHES = node("buried_riches");
    public static final NodeRef WIDE_DIG = node("wide_dig");
    public static final NodeRef MASTERY = SharedNodes.mastery(Skill.EXCAVATION);

    // Archaeology
    public static final NodeRef TREASURE_SENSE = node("treasure_sense");
    public static final NodeRef KEEN_EYE = node("keen_eye");
    public static final NodeRef ARCHAEOLOGIST = node("archaeologist");
    public static final NodeRef GOLD_DIGGER = node("gold_digger");

    // Digging
    public static final NodeRef HARDENED_SHOVELS = node("hardened_shovels");
    public static final NodeRef POWER_DIG = node("power_dig");
    public static final NodeRef EXTENDED_DRILL = node("extended_drill");
    public static final NodeRef QUICK_RECOVERY = SharedNodes.quickRecovery(Skill.EXCAVATION);
    public static final NodeRef MOMENTUM = node("momentum");
    public static final NodeRef GROUND_POUND = node("ground_pound");

    // Utility
    public static final NodeRef RICH_SOIL = node("rich_soil");
    public static final NodeRef GLASSBLOWER = node("glassblower");
    public static final NodeRef CLAY_COLLECTOR = node("clay_collector");
    public static final NodeRef PATH_MAKER = node("path_maker");
    public static final NodeRef FOSSIL_HUNTER = node("fossil_hunter");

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

    private static NodeRef node(String id) {
        return new NodeRef(Skill.EXCAVATION, id);
    }
}
