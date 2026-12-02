package com.camperscrub.skillcraft.skill.swordsmanship;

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
    public static final String WIDE_SPREAD = "wide_spread";
    public static final String BLOODRUSH = "bloodrush";
    public static final String WHIRLWIND = "whirlwind";

    /** Crippling Cuts: bleeding targets move 20% slower. */
    public static final double CRIPPLING_CUTS_SLOW = 0.2;
    /** Exsanguinate: a bleed tick finishes off a mob below 15% health. */
    public static final double EXSANGUINATE_HEALTH = 0.15;
    public static final double DEEP_CUTS_CHANCE = 0.03;
    public static final double OPEN_WOUNDS_DAMAGE = 0.2;
    public static final double LINGERING_WOUNDS_LONGER = 0.5;
    public static final double THIN_BLOOD_DAMAGE = 0.1;
    public static final double HARDENED_BLADES_SAVE = 0.15;
    public static final double KEEN_EDGE_CRIT = 0.05;
    public static final double SWIFT_BLADE_SPEED = 0.03;
    public static final double EXECUTIONER_DAMAGE = 0.05;
    public static final double EXECUTIONER_HEALTH = 0.3;
    public static final double RIPOSTE_DAMAGE = 0.15;
    public static final long RIPOSTE_WINDOW_TICKS = 100;
    public static final double LUNGE_DAMAGE = 2;
    public static final double LUNGE_HEALTH = 0.8;
    public static final int WIDE_SPREAD_TARGETS = 1;
    public static final double WIDE_SPREAD_REACH = 1;
    /** Bloodrush: +0.5 s per hit, up to +10 s per activation. */
    public static final long BLOODRUSH_TICKS_PER_HIT = 10;
    public static final long BLOODRUSH_MAX_TICKS = 200;

    private SwordsmanshipNodes() {
    }

    /** How long a bleed lasts with or without Lingering Wounds. Pure logic. */
    public static long bleedDuration(boolean lingering) {
        return lingering ? Math.round(Rupture.DURATION_TICKS * (1 + LINGERING_WOUNDS_LONGER)) : Rupture.DURATION_TICKS;
    }
}
