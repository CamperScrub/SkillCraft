package com.camperscrub.skillcraft.skill.mining;

/**
 * The ids of Mining's tree nodes and capstones (see {@code SkillTrees.MINING}), and the numbers
 * the simpler ones use. The bigger perks keep their numbers in their own class.
 */
public final class MiningNodes {

    // Milestone track
    public static final String VEIN_MINER = "vein_miner";
    public static final String JACKPOT = "jackpot";
    public static final String TUNNEL_BORE = "tunnel_bore";

    // Prospector
    public static final String RICH_VEINS = "rich_veins";
    public static final String GEM_SENSE = "gem_sense";
    public static final String SMELTERS_TOUCH = "smelters_touch";
    public static final String MAGNETISM = "magnetism";

    // Demolition
    public static final String HARDENED_PICKS = "hardened_picks";
    public static final String SWIFT_STRIKES = "swift_strikes";
    public static final String OVERDRIVE = "overdrive";
    public static final String DETONATE = "detonate";

    // Delver
    public static final String DEEP_SENSE = "deep_sense";
    public static final String DEEPSLATE_RICHES = "deepslate_riches";
    public static final String SPELUNKER = "spelunker";
    public static final String DEEP_DWELLER = "deep_dweller";

    public static final double RICH_VEINS_YIELD = 5;
    public static final double GEM_SENSE_YIELD = 10;
    public static final double DEEPSLATE_RICHES_YIELD = 10;
    public static final double HARDENED_PICKS_SAVE = 0.15;
    public static final float SWIFT_STRIKES_SPEED = 0.05f;
    public static final int DEEP_SENSE_BLOCKS = 4;

    private MiningNodes() {
    }
}
