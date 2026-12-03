package com.camperscrub.skillcraft.skill.mining;

import com.camperscrub.skillcraft.config.Config;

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
    public static final String EXTENDED_BREAKER = "extended_breaker";
    public static final String OVERDRIVE = "overdrive";
    public static final String DETONATE = "detonate";

    // Delver
    public static final String DEEP_SENSE = "deep_sense";
    public static final String DEEPSLATE_RICHES = "deepslate_riches";
    public static final String SPELUNKER = "spelunker";
    public static final String DEEP_DWELLER = "deep_dweller";

    // Numbers from config/skillcraft.json, read fresh each time so /skillcraft reload applies.

    public static double richVeinsYield() {
        return Config.get().mining.richVeinsYieldPerRank;
    }

    public static double gemSenseYield() {
        return Config.get().mining.gemSenseYieldPerRank;
    }

    public static double deepslateRichesYield() {
        return Config.get().mining.deepslateRichesYieldPerRank;
    }

    public static double hardenedPicksSave() {
        return Config.get().mining.hardenedPicksSavePerRank;
    }

    public static double swiftStrikesSpeed() {
        return Config.get().mining.swiftStrikesSpeedPerRank;
    }

    public static int deepSenseBlocks() {
        return Config.get().mining.deepSenseBlocksPerRank;
    }

    private MiningNodes() {
    }
}
