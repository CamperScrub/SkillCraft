package com.camperscrub.skillcraft.skill.herbalism;

import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.tree.SkillTrees;
import com.camperscrub.skillcraft.tree.TreeNode;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HerbalismTest {

    @Test
    void regrowthUnlocksAt400AndAddsAQuarterEveryHundredLevels() {
        assertEquals(0, Regrowth.atLevel(399), 1e-9);
        assertEquals(0.25, Regrowth.atLevel(400), 1e-9);
        assertEquals(0.5, Regrowth.atLevel(500), 1e-9);
        assertEquals(1.0, Regrowth.atLevel(700), 1e-9);
        assertEquals(1.75, Regrowth.atLevel(1000), 1e-9);
        assertTrue(Regrowth.unlockedBetween(399, 400));
        assertTrue(Regrowth.improvedBetween(400, 500));
    }

    @Test
    void regrowthWorksLikeYield() {
        // 150%: one stage for certain, a second when the roll is under 50%.
        assertEquals(1, Regrowth.stages(1.5, 0.6, 7));
        assertEquals(2, Regrowth.stages(1.5, 0.4, 7));
        // 25%: nothing for certain, one stage on a roll under 25%.
        assertEquals(0, Regrowth.stages(0.25, 0.3, 7));
        assertEquals(1, Regrowth.stages(0.25, 0.2, 7));
    }

    @Test
    void aReplantedCropIsNeverFullyGrown() {
        assertEquals(2, Regrowth.stages(1.75, 0.0, 7)); // 1 for certain, 1 more on a low roll
        assertEquals(2, Regrowth.stages(9.0, 0.0, 3)); // a 3-stage crop (age 0 to 3) stops at age 2
        assertEquals(0, Regrowth.stages(9.0, 0.0, 1)); // a crop with two ages stays at 0
    }

    @Test
    void mulcherKeepsTheLeftoverSeedsForNextTime() {
        SeedMulcher mulcher = new SeedMulcher();
        UUID player = UUID.randomUUID();
        assertEquals(0, mulcher.add(player, 5, 8));
        assertEquals(1, mulcher.add(player, 4, 8)); // 9 seeds: one bone meal, 1 left
        assertEquals(2, mulcher.add(player, 15, 8)); // 16 seeds: two bone meal, none left
        assertEquals(0, mulcher.add(player, 0, 8));
        mulcher.forget(player);
        assertEquals(0, mulcher.add(player, 7, 8));
    }

    @Test
    void steadyPulseNeverRollsAndTheDefaultIsOneInFive() {
        assertEquals(1.0, GrowthPulse.chance(true));
        assertEquals(0.2, GrowthPulse.chance(false), 1e-9);
    }

    @Test
    void theTreeBranchesCostWhatTheDesignSays() {
        var tree = SkillTrees.of(Skill.HERBALISM);
        assertEquals(150, tree.totalCost());
        for (var branch : java.util.Map.of("harvester", 45, "surge", 76, "grower", 29).entrySet()) {
            int cost = tree.nodes().stream().filter(node -> node.branch().equals(branch.getKey()))
                    .filter(node -> !node.id().equals("gourd_farmer") && !node.id().equals("wide_reap"))
                    .mapToInt(TreeNode::totalCost).sum();
            assertEquals(branch.getValue(), cost, branch.getKey());
        }
    }

    @Test
    void patchesGrowByTheWiderStrokesRank() {
        assertEquals(1, HerbalismNodes.patchRadius(0)); // 3×3
        assertEquals(4, HerbalismNodes.patchRadius(3)); // 9×9
        assertEquals(7, HerbalismNodes.pulseRadius(4)); // 3 blocks, up to 7
        assertEquals(3, HerbalismNodes.wideTillRadius(3)); // 7×7
    }
}
