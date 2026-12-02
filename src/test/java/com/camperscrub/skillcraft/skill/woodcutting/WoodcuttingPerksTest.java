package com.camperscrub.skillcraft.skill.woodcutting;

import com.camperscrub.skillcraft.perk.AbilityExtender;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.tree.SkillTrees;
import com.camperscrub.skillcraft.tree.TreeNode;
import net.minecraft.util.RandomSource;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WoodcuttingPerksTest {

    @Test
    void widerSweepAddsTenLogsPerRankOnceSweepIsUnlocked() {
        assertEquals(0, SweepHandler.sweepLogs(399, 3)); // nothing to widen yet
        assertEquals(10, SweepHandler.sweepLogs(400, 0));
        assertEquals(40, SweepHandler.sweepLogs(400, 3));
        assertEquals(100, SweepHandler.sweepLogs(1000, 3));
    }

    @Test
    void replanterFindsTheSaplingByName() {
        assertEquals(List.of("oak_sapling", "oak_propagule", "oak_fungus"), Replanter.saplingPaths("oak_log"));
        assertEquals("dark_oak_sapling", Replanter.saplingPaths("stripped_dark_oak_wood").getFirst());
        assertEquals("mangrove_propagule", Replanter.saplingPaths("mangrove_log").get(1));
        assertEquals("crimson_fungus", Replanter.saplingPaths("crimson_stem").get(2));
        assertEquals("warped_fungus", Replanter.saplingPaths("stripped_warped_hyphae").get(2));
        assertTrue(Replanter.saplingPaths("mushroom_block").isEmpty());
        assertTrue(Replanter.saplingPaths("_log").isEmpty());
    }

    @Test
    void momentumAddsAQuarterSecondPerLogUpToTenSeconds() {
        long per = WoodcuttingNodes.MOMENTUM_TICKS_PER_LOG;
        long max = WoodcuttingNodes.MOMENTUM_MAX_TICKS;
        assertEquals(5, AbilityExtender.ticksToAdd(0, per, max));
        assertEquals(3, AbilityExtender.ticksToAdd(197, per, max));
        assertEquals(0, AbilityExtender.ticksToAdd(200, per, max));
    }

    @Test
    void greenThumbAddsAQuarterOfVanillaGrowthPerRank() {
        double vanillaPerCheck = 3.0 / 4096.0 * 20;
        assertEquals(0, GreenThumb.bonusChance(0));
        assertEquals(0.25 * vanillaPerCheck, GreenThumb.bonusChance(1), 1e-12);
        assertEquals(0.5 * vanillaPerCheck, GreenThumb.bonusChance(2), 1e-12);
    }

    @Test
    void sawmillGivesFourPlanksPerLogPlusAQuarterOnAverage() {
        RandomSource random = RandomSource.create(42);
        int logs = 10_000;
        int planks = Sawmill.planksFor(logs, random);
        assertTrue(planks >= logs * 4 && planks <= logs * 5);
        assertEquals(4.25, (double) planks / logs, 0.03);
    }

    @Test
    void onlySawmillAndGlassblowerCanBeSwitched() {
        for (Skill skill : Skill.values()) {
            for (TreeNode node : SkillTrees.of(skill).nodes()) {
                boolean expected = node.id().equals("sawmill") || node.id().equals("glassblower");
                assertEquals(expected, node.switchable(), node.id());
            }
        }
    }

    @Test
    void everyWoodcuttingIdIsInTheTree() {
        for (String id : List.of(WoodcuttingNodes.BOUNTIFUL_LOGS, WoodcuttingNodes.REPLANTER,
                WoodcuttingNodes.GOLDEN_HARVEST, WoodcuttingNodes.ORCHARDIST, WoodcuttingNodes.FORAGER,
                WoodcuttingNodes.HARDENED_AXES, WoodcuttingNodes.SHARP_AXES, WoodcuttingNodes.WIDER_SWEEP,
                WoodcuttingNodes.MOMENTUM, WoodcuttingNodes.HURL, WoodcuttingNodes.GREEN_THUMB,
                WoodcuttingNodes.MUSHROOM_LOGGER, WoodcuttingNodes.SAWMILL)) {
            assertTrue(SkillTrees.WOODCUTTING.node(id).isPresent(), id);
        }
        for (String id : List.of(WoodcuttingNodes.LEAF_FALL, WoodcuttingNodes.TIMBER, WoodcuttingNodes.FOREST_WALKER)) {
            assertTrue(SkillTrees.WOODCUTTING.capstones().stream().anyMatch(c -> c.id().equals(id)), id);
        }
    }
}
