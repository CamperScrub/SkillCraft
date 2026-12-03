package com.camperscrub.skillcraft.skill.swordsmanship;

import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.skill.NodeRef;
import com.camperscrub.skillcraft.skill.SharedNodes;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.util.Ticks;

/**
 * Swordsmanship's tree nodes and capstones (see {@code SkillTrees.SWORDSMANSHIP}), and
 * the numbers the simpler ones use. The bigger perks keep their numbers in their own class.
 */
public final class SwordsmanshipNodes {

    // Milestone track (Mastery, at level 1000, is the same in every tree)
    public static final NodeRef CRIPPLING_CUTS = node("crippling_cuts");
    public static final NodeRef BLADE_DANCER = node("blade_dancer");
    public static final NodeRef EXSANGUINATE = node("exsanguinate");
    public static final NodeRef MASTERY = SharedNodes.mastery(Skill.SWORDSMANSHIP);

    // Bleeder
    public static final NodeRef DEEP_CUTS = node("deep_cuts");
    public static final NodeRef OPEN_WOUNDS = node("open_wounds");
    public static final NodeRef LINGERING_WOUNDS = node("lingering_wounds");
    public static final NodeRef THIN_BLOOD = node("thin_blood");

    // Duelist
    public static final NodeRef HARDENED_BLADES = node("hardened_blades");
    public static final NodeRef KEEN_EDGE = node("keen_edge");
    public static final NodeRef SWIFT_BLADE = node("swift_blade");
    public static final NodeRef EXECUTIONER = node("executioner");
    public static final NodeRef RIPOSTE = node("riposte");
    public static final NodeRef LUNGE = node("lunge");

    // Serrated
    public static final NodeRef EXTENDED_STRIKES = node("extended_strikes");
    public static final NodeRef QUICK_RECOVERY = SharedNodes.quickRecovery(Skill.SWORDSMANSHIP);
    public static final NodeRef WIDE_SPREAD = node("wide_spread");
    public static final NodeRef BLOODRUSH = node("bloodrush");
    public static final NodeRef WHIRLWIND = node("whirlwind");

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

    private static NodeRef node(String id) {
        return new NodeRef(Skill.SWORDSMANSHIP, id);
    }

    /** How long a bleed lasts with or without Lingering Wounds. Pure logic. */
    public static long bleedDuration(boolean lingering) {
        return lingering ? Math.round(Rupture.DURATION_TICKS * (1 + lingeringWoundsLonger())) : Rupture.DURATION_TICKS;
    }
}
