package com.camperscrub.skillcraft.skill.swordsmanship;

import com.camperscrub.skillcraft.util.Ticks;
import com.camperscrub.skillcraft.config.Config;

/**
 * The ids of Swordsmanship's tree nodes and capstones (see {@code SkillTrees.SWORDSMANSHIP}), and
 * the numbers the simpler ones use. The bigger perks keep their numbers in their own class.
 */
public final class SwordsmanshipNodes {

    // Milestone track
    public static final String CRIPPLING_CUTS = "crippling_cuts";
    public static final String BLADE_DANCER = "blade_dancer";
    public static final String EXSANGUINATE = "exsanguinate";

    // Bleeder
    public static final String DEEP_CUTS = "deep_cuts";
    public static final String OPEN_WOUNDS = "open_wounds";
    public static final String LINGERING_WOUNDS = "lingering_wounds";
    public static final String THIN_BLOOD = "thin_blood";

    // Duelist
    public static final String HARDENED_BLADES = "hardened_blades";
    public static final String KEEN_EDGE = "keen_edge";
    public static final String SWIFT_BLADE = "swift_blade";
    public static final String EXECUTIONER = "executioner";
    public static final String RIPOSTE = "riposte";
    public static final String LUNGE = "lunge";

    // Serrated
    public static final String EXTENDED_STRIKES = "extended_strikes";
    public static final String WIDE_SPREAD = "wide_spread";
    public static final String BLOODRUSH = "bloodrush";
    public static final String WHIRLWIND = "whirlwind";

    // Numbers from config/skillcraft.json, read fresh each time so /skillcraft reload applies.

    public static double cripplingCutsSlow() {
        return Config.get().swordsmanship.cripplingCutsSlow;
    }

    public static double exsanguinateHealth() {
        return Config.get().swordsmanship.exsanguinateHealth;
    }

    public static double deepCutsChance() {
        return Config.get().swordsmanship.deepCutsChancePerRank;
    }

    public static double openWoundsDamage() {
        return Config.get().swordsmanship.openWoundsDamagePerRank;
    }

    public static double lingeringWoundsLonger() {
        return Config.get().swordsmanship.lingeringWoundsLonger;
    }

    public static double thinBloodDamage() {
        return Config.get().swordsmanship.thinBloodDamage;
    }

    public static double hardenedBladesSave() {
        return Config.get().swordsmanship.hardenedBladesSavePerRank;
    }

    public static double keenEdgeCrit() {
        return Config.get().swordsmanship.keenEdgeCritPerRank;
    }

    public static double swiftBladeSpeed() {
        return Config.get().swordsmanship.swiftBladeSpeedPerRank;
    }

    public static double executionerDamage() {
        return Config.get().swordsmanship.executionerDamagePerRank;
    }

    public static double executionerHealth() {
        return Config.get().swordsmanship.executionerHealth;
    }

    public static double riposteDamage() {
        return Config.get().swordsmanship.riposteDamage;
    }

    /** In ticks (the config has seconds). */
    public static long riposteWindowTicks() {
        return Ticks.ofSeconds(Config.get().swordsmanship.riposteWindowSeconds);
    }

    public static double lungeDamage() {
        return Config.get().swordsmanship.lungeDamage;
    }

    public static double lungeHealth() {
        return Config.get().swordsmanship.lungeHealth;
    }

    public static int wideSpreadTargets() {
        return Config.get().swordsmanship.wideSpreadTargetsPerRank;
    }

    public static double wideSpreadReach() {
        return Config.get().swordsmanship.wideSpreadReachPerRank;
    }

    public static long bloodrushTicksPerHit() {
        return Config.get().swordsmanship.bloodrushTicksPerHit;
    }

    public static long bloodrushMaxTicks() {
        return Config.get().swordsmanship.bloodrushMaxTicks;
    }

    private SwordsmanshipNodes() {
    }

    /** How long a bleed lasts with or without Lingering Wounds. Pure logic. */
    public static long bleedDuration(boolean lingering) {
        return lingering ? Math.round(Rupture.DURATION_TICKS * (1 + lingeringWoundsLonger())) : Rupture.DURATION_TICKS;
    }
}
