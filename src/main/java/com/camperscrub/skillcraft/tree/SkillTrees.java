package com.camperscrub.skillcraft.tree;

import com.camperscrub.skillcraft.skill.Skill;

import java.util.EnumMap;
import java.util.Map;

/**
 * The four skill trees, decided on 2 December 2026 (design doc: each skill's "Skill tree"
 * section). Shared by the server and client so both always agree. Each tree's branches cost
 * exactly 150 points; a branch reads top down, each node needing the one above it.
 *
 * <p>Node and capstone ids are saved, so never rename one after release.
 */
public final class SkillTrees {

    public static final SkillTree MINING = SkillTree.builder(Skill.MINING)
            .capstones("vein_miner", "jackpot", "tunnel_bore", "mastery")
            .branch("prospector")
            .node("rich_veins", 30, 5, 3)
            .node("gem_sense", 200, 3, 5)
            .choice("smelters_touch", "magnetism", 300, 1, 10)
            .branch("demolition")
            .node("hardened_picks", 30, 3, 3)
            .node("swift_strikes", 100, 4, 4)
            .node("extended_breaker", 150, 3, 5)
            .node("quick_recovery", 250, 3, 4)
            .choice("overdrive", "detonate", 400, 1, 12)
            .branch("delver")
            .node("deep_sense", 75, 3, 4)
            .node("deepslate_riches", 200, 3, 4)
            .node("spelunker", 300, 3, 4)
            .node("deep_dweller", 600, 1, 10)
            .build();

    public static final SkillTree WOODCUTTING = SkillTree.builder(Skill.WOODCUTTING)
            .capstones("leaf_fall", "timber", "forest_walker", "mastery")
            .branch("lumberjack")
            .node("bountiful_logs", 30, 5, 3)
            .switchable("replanter", 150, 1, 8)
            .node("golden_harvest", 200, 3, 4)
            .choice("orchardist", "forager", 300, 1, 10)
            .branch("frenzy")
            .node("hardened_axes", 30, 3, 3)
            .node("sharp_axes", 100, 4, 4)
            .node("extended_frenzy", 150, 3, 5)
            .node("quick_recovery", 250, 3, 4)
            .node("wider_sweep", 400, 3, 4)
            .choice("momentum", "hurl", 400, 1, 12)
            .branch("forester")
            .node("green_thumb", 75, 2, 4)
            .node("mushroom_logger", 200, 1, 9)
            .switchable("sawmill", 400, 1, 12)
            .build();

    public static final SkillTree EXCAVATION = SkillTree.builder(Skill.EXCAVATION)
            .capstones("dowsing", "buried_riches", "wide_dig", "mastery")
            .branch("archaeology")
            .node("treasure_sense", 30, 5, 3)
            .choice("archaeologist", "gold_digger", 300, 1, 10)
            .node("keen_eye", 400, 3, 5)
            .branch("digging")
            .node("hardened_shovels", 30, 3, 3)
            .node("power_dig", 100, 4, 4)
            .node("extended_drill", 150, 3, 5)
            .node("quick_recovery", 250, 3, 4)
            .choice("momentum", "ground_pound", 400, 1, 12)
            .branch("utility")
            .node("rich_soil", 75, 3, 4)
            .switchable("glassblower", 150, 1, 8)
            .node("clay_collector", 200, 2, 4)
            .node("path_maker", 300, 1, 8)
            .node("fossil_hunter", 600, 1, 10)
            .build();

    public static final SkillTree SWORDSMANSHIP = SkillTree.builder(Skill.SWORDSMANSHIP)
            .capstones("crippling_cuts", "blade_dancer", "exsanguinate", "mastery")
            .branch("bleeder")
            .node("deep_cuts", 30, 5, 3)
            .node("open_wounds", 200, 3, 5)
            .choice("lingering_wounds", "thin_blood", 300, 1, 10)
            .branch("duelist")
            .node("hardened_blades", 30, 3, 3)
            .node("keen_edge", 100, 4, 4)
            .node("swift_blade", 150, 3, 4)
            .node("executioner", 250, 3, 4)
            .choice("riposte", "lunge", 400, 1, 12)
            .branch("serrated")
            .node("extended_strikes", 150, 3, 5)
            .node("quick_recovery", 250, 3, 4)
            .node("wide_spread", 250, 2, 5)
            .choice("bloodrush", "whirlwind", 400, 1, 12)
            .build();

    private static final Map<Skill, SkillTree> BY_SKILL = new EnumMap<>(Map.of(
            Skill.MINING, MINING,
            Skill.WOODCUTTING, WOODCUTTING,
            Skill.EXCAVATION, EXCAVATION,
            Skill.SWORDSMANSHIP, SWORDSMANSHIP));

    private SkillTrees() {
    }

    public static SkillTree of(Skill skill) {
        SkillTree tree = BY_SKILL.get(skill);
        if (tree == null) {
            throw new IllegalArgumentException("No tree for " + skill.id());
        }
        return tree;
    }
}
