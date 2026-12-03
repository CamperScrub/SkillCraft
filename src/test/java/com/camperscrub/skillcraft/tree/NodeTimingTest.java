package com.camperscrub.skillcraft.tree;

import com.camperscrub.skillcraft.ability.AbilityTimings;
import com.camperscrub.skillcraft.perk.TreeAbilityTuning;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.skill.excavation.RefinedFinds;
import com.camperscrub.skillcraft.skill.woodcutting.Sweep;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** A node should do something the moment it can be bought. */
class NodeTimingTest {

    private final SkillPointRules points = new SkillPointRules();

    @Test
    void everyNodeIsAffordableAtItsLevel() {
        for (Skill skill : Skill.values()) {
            for (TreeNode node : SkillTrees.of(skill).nodes()) {
                assertTrue(points.pointsAt(node.minLevel()) >= node.costPerRank(),
                        skill.id() + "." + node.id() + " opens before there are points to buy it");
            }
        }
    }

    @Test
    void nodesThatBoostAPassiveOpenWithIt() {
        assertTrue(SkillTrees.WOODCUTTING.node("wider_sweep").orElseThrow().minLevel() >= Sweep.UNLOCK_LEVEL);
        assertTrue(SkillTrees.EXCAVATION.node("keen_eye").orElseThrow().minLevel() >= RefinedFinds.UNLOCK_LEVEL);
    }

    @Test
    void nodesThatChangeTheSuperAbilityOpenAfterIt() {
        Map<Skill, List<String>> abilityNodes = Map.of(
                Skill.MINING, List.of("extended_breaker", "quick_recovery", "overdrive", "detonate", "deep_sense", "deep_dweller"),
                Skill.WOODCUTTING, List.of("extended_frenzy", "quick_recovery", "momentum"),
                Skill.EXCAVATION, List.of("extended_drill", "quick_recovery", "momentum", "power_dig"),
                Skill.SWORDSMANSHIP, List.of("extended_strikes", "quick_recovery", "wide_spread", "bloodrush"));
        abilityNodes.forEach((skill, ids) -> {
            for (String id : ids) {
                assertTrue(SkillTrees.of(skill).node(id).orElseThrow().minLevel() >= AbilityTimings.UNLOCK_LEVEL,
                        skill.id() + "." + id);
            }
            assertTrue(ids.contains(TreeAbilityTuning.extendedNode(skill).id()), skill.id());
        });
    }

    @Test
    void branchLevelsNeverGoDown() {
        for (Skill skill : Skill.values()) {
            for (TreeLayout.Column column : TreeLayout.columns(SkillTrees.of(skill))) {
                int previous = 0;
                for (TreeNode node : column.nodes()) {
                    assertTrue(node.minLevel() >= previous, skill.id() + "." + node.id() + " is above a higher-level node");
                    previous = node.minLevel();
                }
            }
        }
    }
}
