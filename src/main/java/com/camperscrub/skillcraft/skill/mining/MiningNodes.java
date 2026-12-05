package com.camperscrub.skillcraft.skill.mining;

import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.skill.NodeRef;
import com.camperscrub.skillcraft.skill.SharedNodes;
import com.camperscrub.skillcraft.skill.Skill;

/**
 * Mining's tree nodes and capstones (see {@code SkillTrees.MINING}), and the numbers
 * the simpler ones use. The bigger perks keep their numbers in their own class.
 */
public final class MiningNodes {

    // Milestone track (Mastery, at level 1000, is the same in every tree)
    public static final NodeRef MOTHERLODE = node("motherlode");
    public static final NodeRef JACKPOT = node("jackpot");
    public static final NodeRef TUNNEL_BORE = node("tunnel_bore");
    public static final NodeRef MASTERY = SharedNodes.mastery(Skill.MINING);

    // Prospector
    public static final NodeRef WIDER_REACH = node("wider_reach");
    public static final NodeRef RICH_VEINS = node("rich_veins");
    public static final NodeRef GEM_SENSE = node("gem_sense");
    public static final NodeRef SMELTERS_TOUCH = node("smelters_touch");
    public static final NodeRef MAGNETISM = node("magnetism");

    // Demolition
    public static final NodeRef HARDENED_PICKS = node("hardened_picks");
    public static final NodeRef SWIFT_STRIKES = node("swift_strikes");
    public static final NodeRef EXTENDED_BREAKER = node("extended_breaker");
    public static final NodeRef QUICK_RECOVERY = SharedNodes.quickRecovery(Skill.MINING);
    public static final NodeRef OVERDRIVE = node("overdrive");
    public static final NodeRef DETONATE = node("detonate");

    // Delver
    public static final NodeRef DEEP_SENSE = node("deep_sense");
    public static final NodeRef DEEPSLATE_RICHES = node("deepslate_riches");
    public static final NodeRef SPELUNKER = node("spelunker");
    public static final NodeRef DEEP_DWELLER = node("deep_dweller");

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

    private static NodeRef node(String id) {
        return new NodeRef(Skill.MINING, id);
    }
}
