package com.camperscrub.skillcraft.tree;

import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.skill.excavation.ExcavationNodes;
import com.camperscrub.skillcraft.skill.herbalism.HerbalismNodes;
import com.camperscrub.skillcraft.skill.mining.MiningNodes;
import com.camperscrub.skillcraft.skill.swordsmanship.SwordsmanshipNodes;
import com.camperscrub.skillcraft.skill.woodcutting.WoodcuttingNodes;

import java.util.EnumMap;
import java.util.Map;

/**
 * The five skill trees, decided on 2 December 2026 (design doc: each skill's "Skill tree"
 * section). Shared by the server and client so both always agree. Each tree's branches cost
 * exactly 150 points; a branch reads top down, each node needing the one above it.
 *
 * <p>Node and capstone ids are saved, so never rename one after release. They're defined once, in
 * each skill's {@code *Nodes} class as a {@link com.camperscrub.skillcraft.skill.NodeRef}, so the
 * perks that read a node and the tree that sells it can't disagree on its spelling or its skill.
 */
public final class SkillTrees {

    public static final SkillTree MINING = SkillTree.builder(Skill.MINING)
            .capstones(MiningNodes.MOTHERLODE, MiningNodes.JACKPOT,
                    MiningNodes.TUNNEL_BORE, MiningNodes.MASTERY)
            .branch("prospector")
            .node(MiningNodes.WIDER_REACH, 30, 7, 1)
            .node(MiningNodes.RICH_VEINS, 30, 5, 3)
            .node(MiningNodes.GEM_SENSE, 200, 3, 5)
            .choice(MiningNodes.SMELTERS_TOUCH, MiningNodes.MAGNETISM, 300, 1, 10)
            .branch("demolition")
            .node(MiningNodes.HARDENED_PICKS, 30, 3, 3)
            .node(MiningNodes.SWIFT_STRIKES, 100, 4, 3)
            .node(MiningNodes.EXTENDED_BREAKER, 150, 3, 5)
            .node(MiningNodes.QUICK_RECOVERY, 250, 3, 4)
            .choice(MiningNodes.OVERDRIVE, MiningNodes.DETONATE, 400, 1, 12)
            .branch("delver")
            .node(MiningNodes.DEEP_SENSE, 75, 3, 4)
            .node(MiningNodes.DEEPSLATE_RICHES, 200, 3, 3)
            .node(MiningNodes.SPELUNKER, 300, 3, 4)
            .node(MiningNodes.DEEP_DWELLER, 600, 1, 10)
            .build();

    public static final SkillTree WOODCUTTING = SkillTree.builder(Skill.WOODCUTTING)
            .capstones(WoodcuttingNodes.LEAF_FALL, WoodcuttingNodes.TIMBER,
                    WoodcuttingNodes.FOREST_WALKER, WoodcuttingNodes.MASTERY)
            .branch("lumberjack")
            .node(WoodcuttingNodes.BOUNTIFUL_LOGS, 30, 5, 3)
            .switchable(WoodcuttingNodes.REPLANTER, 150, 1, 8)
            .node(WoodcuttingNodes.GOLDEN_HARVEST, 200, 3, 4)
            .choice(WoodcuttingNodes.ORCHARDIST, WoodcuttingNodes.FORAGER, 300, 1, 10)
            .branch("frenzy")
            .node(WoodcuttingNodes.HARDENED_AXES, 30, 3, 3)
            .node(WoodcuttingNodes.SHARP_AXES, 100, 4, 4)
            .node(WoodcuttingNodes.EXTENDED_FRENZY, 150, 3, 5)
            .node(WoodcuttingNodes.QUICK_RECOVERY, 250, 3, 4)
            .node(WoodcuttingNodes.WIDER_SWEEP, 400, 3, 4)
            .choice(WoodcuttingNodes.MOMENTUM, WoodcuttingNodes.HURL, 400, 1, 12)
            .branch("forester")
            .node(WoodcuttingNodes.GREEN_THUMB, 75, 2, 4)
            .node(WoodcuttingNodes.MUSHROOM_LOGGER, 200, 1, 9)
            .switchable(WoodcuttingNodes.SAWMILL, 400, 1, 12)
            .build();

    public static final SkillTree EXCAVATION = SkillTree.builder(Skill.EXCAVATION)
            .capstones(ExcavationNodes.DOWSING, ExcavationNodes.BURIED_RICHES,
                    ExcavationNodes.WIDE_DIG, ExcavationNodes.MASTERY)
            .branch("archaeology")
            .node(ExcavationNodes.TREASURE_SENSE, 30, 5, 3)
            .choice(ExcavationNodes.ARCHAEOLOGIST, ExcavationNodes.GOLD_DIGGER, 300, 1, 10)
            .node(ExcavationNodes.KEEN_EYE, 400, 3, 5)
            .branch("digging")
            .node(ExcavationNodes.HARDENED_SHOVELS, 30, 3, 3)
            .node(ExcavationNodes.POWER_DIG, 100, 4, 4)
            .node(ExcavationNodes.EXTENDED_DRILL, 150, 3, 5)
            .node(ExcavationNodes.QUICK_RECOVERY, 250, 3, 4)
            .choice(ExcavationNodes.MOMENTUM, ExcavationNodes.GROUND_POUND, 400, 1, 12)
            .branch("utility")
            .node(ExcavationNodes.RICH_SOIL, 75, 3, 4)
            .switchable(ExcavationNodes.GLASSBLOWER, 150, 1, 8)
            .node(ExcavationNodes.CLAY_COLLECTOR, 200, 2, 4)
            .node(ExcavationNodes.PATH_MAKER, 300, 1, 8)
            .node(ExcavationNodes.FOSSIL_HUNTER, 600, 1, 10)
            .build();

    public static final SkillTree HERBALISM = SkillTree.builder(Skill.HERBALISM)
            .capstones(HerbalismNodes.GREEN_FINGERS, HerbalismNodes.BUMPER_CROP,
                    HerbalismNodes.STEADY_PULSE, HerbalismNodes.MASTERY)
            .branch("harvester")
            .node(HerbalismNodes.PLUMP_CROPS, 30, 5, 3)
            .switchable(HerbalismNodes.MULCHER, 150, 1, 8)
            .node(HerbalismNodes.CROSS_POLLINATION, 200, 3, 4)
            .choice(HerbalismNodes.ROOT_FARMER, HerbalismNodes.GOURD_FARMER, 300, 1, 10)
            .branch("surge")
            .node(HerbalismNodes.WIDE_TILL, 30, 3, 3)
            .node(HerbalismNodes.SUNLIT_SURGE, 100, 4, 4)
            .node(HerbalismNodes.EXTENDED_SURGE, 150, 3, 5)
            .node(HerbalismNodes.QUICK_RECOVERY, 250, 3, 4)
            .node(HerbalismNodes.WIDER_STROKES, 400, 3, 4)
            .choice(HerbalismNodes.HARVEST_RUSH, HerbalismNodes.WIDE_REAP, 400, 1, 12)
            .branch("grower")
            .node(HerbalismNodes.LIGHT_STEP, 75, 1, 8)
            .node(HerbalismNodes.THRIFTY_FERTILIZER, 200, 1, 9)
            .switchable(HerbalismNodes.GATHERERS_POUCH, 400, 1, 12)
            .build();

    public static final SkillTree SWORDSMANSHIP = SkillTree.builder(Skill.SWORDSMANSHIP)
            .capstones(SwordsmanshipNodes.CRIPPLING_CUTS, SwordsmanshipNodes.BLADE_DANCER,
                    SwordsmanshipNodes.EXSANGUINATE, SwordsmanshipNodes.MASTERY)
            .branch("bleeder")
            .node(SwordsmanshipNodes.DEEP_CUTS, 30, 5, 3)
            .node(SwordsmanshipNodes.OPEN_WOUNDS, 200, 3, 5)
            .choice(SwordsmanshipNodes.LINGERING_WOUNDS, SwordsmanshipNodes.THIN_BLOOD, 300, 1, 10)
            .branch("duelist")
            .node(SwordsmanshipNodes.HARDENED_BLADES, 30, 3, 3)
            .node(SwordsmanshipNodes.KEEN_EDGE, 100, 4, 4)
            .node(SwordsmanshipNodes.SWIFT_BLADE, 150, 3, 4)
            .node(SwordsmanshipNodes.EXECUTIONER, 250, 3, 4)
            .choice(SwordsmanshipNodes.RIPOSTE, SwordsmanshipNodes.LUNGE, 400, 1, 12)
            .branch("serrated")
            .node(SwordsmanshipNodes.EXTENDED_STRIKES, 150, 3, 5)
            .node(SwordsmanshipNodes.QUICK_RECOVERY, 250, 3, 4)
            .node(SwordsmanshipNodes.WIDE_SPREAD, 250, 2, 5)
            .choice(SwordsmanshipNodes.BLOODRUSH, SwordsmanshipNodes.WHIRLWIND, 400, 1, 12)
            .build();

    private static final Map<Skill, SkillTree> BY_SKILL = new EnumMap<>(Map.of(
            Skill.MINING, MINING,
            Skill.WOODCUTTING, WOODCUTTING,
            Skill.EXCAVATION, EXCAVATION,
            Skill.HERBALISM, HERBALISM,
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
