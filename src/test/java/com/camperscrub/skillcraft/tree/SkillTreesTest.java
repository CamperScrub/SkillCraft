package com.camperscrub.skillcraft.tree;

import com.camperscrub.skillcraft.skill.NodeRef;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.skill.excavation.ExcavationNodes;
import com.camperscrub.skillcraft.skill.swordsmanship.SwordsmanshipNodes;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class SkillTreesTest {

    @Test
    void everySkillHasATree() {
        for (Skill skill : Skill.values()) {
            assertEquals(skill, SkillTrees.of(skill).skill());
        }
    }

    @Test
    void everyTreeCostsExactly150() {
        for (Skill skill : Skill.values()) {
            assertEquals(150, SkillTrees.of(skill).totalCost(), skill.id());
        }
    }

    @Test
    void branchCostsMatchTheDesignDoc() {
        assertEquals(47, branchCost(SkillTrees.MINING, "prospector"));
        assertEquals(60, branchCost(SkillTrees.MINING, "demolition"));
        assertEquals(43, branchCost(SkillTrees.MINING, "delver"));
        assertEquals(45, branchCost(SkillTrees.WOODCUTTING, "lumberjack"));
        assertEquals(76, branchCost(SkillTrees.WOODCUTTING, "frenzy"));
        assertEquals(29, branchCost(SkillTrees.WOODCUTTING, "forester"));
        assertEquals(40, branchCost(SkillTrees.EXCAVATION, "archaeology"));
        assertEquals(64, branchCost(SkillTrees.EXCAVATION, "digging"));
        assertEquals(46, branchCost(SkillTrees.EXCAVATION, "utility"));
        assertEquals(40, branchCost(SkillTrees.SWORDSMANSHIP, "bleeder"));
        assertEquals(61, branchCost(SkillTrees.SWORDSMANSHIP, "duelist"));
        assertEquals(49, branchCost(SkillTrees.SWORDSMANSHIP, "serrated"));
    }

    @Test
    void capstonesSitOnTheFourMilestonesInOrder() {
        for (Skill skill : Skill.values()) {
            List<Capstone> capstones = SkillTrees.of(skill).capstones();
            assertEquals(List.of(250, 500, 750, 1000), capstones.stream().map(Capstone::level).toList());
            assertEquals("mastery", capstones.get(3).id(), "level 1000 is always Mastery");
        }
    }

    @Test
    void parentsAndChoicesPointAtRealNodes() {
        for (Skill skill : Skill.values()) {
            SkillTree tree = SkillTrees.of(skill);
            for (TreeNode node : tree.nodes()) {
                node.parent().ifPresent(parent -> {
                    TreeNode above = tree.node(parent).orElseThrow();
                    assertEquals(node.branch(), above.branch(), node.id() + "'s parent is in another branch");
                    assertTrue(above.minLevel() <= node.minLevel(), node.id() + " unlocks before its parent");
                });
                node.excludes().ifPresent(other -> {
                    TreeNode pair = tree.node(other).orElseThrow();
                    assertEquals(node.id(), pair.excludes().orElseThrow(), "choices must lock each other");
                    assertEquals(node.totalCost(), pair.totalCost());
                });
            }
        }
    }

    @Test
    void eachBranchHasExactlyOneRoot() {
        for (Skill skill : Skill.values()) {
            SkillTree tree = SkillTrees.of(skill);
            Set<String> branches = tree.nodes().stream().map(TreeNode::branch).collect(Collectors.toSet());
            assertEquals(3, branches.size(), skill.id() + " should have three branches");
            for (String branch : branches) {
                long roots = tree.nodes().stream()
                        .filter(node -> node.branch().equals(branch) && node.parent().isEmpty())
                        .count();
                assertEquals(1, roots, branch);
            }
        }
    }

    @Test
    void duplicateIdsAreRejected() {
        SkillTree.Builder builder = SkillTree.builder(Skill.MINING)
                .capstones(mining("a"), mining("b"), mining("c"), mining("d"))
                .branch("one")
                .node(mining("same"), 0, 1, 1);
        assertThrows(IllegalArgumentException.class, () -> builder.node(mining("same"), 0, 1, 1));
    }

    @Test
    void anotherSkillsNodeIsRejected() {
        SkillTree.Builder builder = SkillTree.builder(Skill.MINING).branch("one");
        assertThrows(IllegalArgumentException.class, () -> builder.node(ExcavationNodes.RICH_SOIL, 0, 1, 1));
        assertThrows(IllegalArgumentException.class,
                () -> builder.capstones(mining("a"), mining("b"), mining("c"), SwordsmanshipNodes.MASTERY));
    }

    private static NodeRef mining(String id) {
        return new NodeRef(Skill.MINING, id);
    }

    @Test
    void translationKeysIncludeTheSkill() {
        assertEquals("tree.skillcraft.mining.rich_veins", SkillTrees.MINING.translationKey("rich_veins"));
    }

    private static int branchCost(SkillTree tree, String branch) {
        int total = 0;
        Set<String> counted = new java.util.HashSet<>();
        for (TreeNode node : tree.nodes()) {
            if (!node.branch().equals(branch) || node.excludes().map(counted::contains).orElse(false)) {
                continue;
            }
            counted.add(node.id());
            total += node.totalCost();
        }
        return total;
    }
}
