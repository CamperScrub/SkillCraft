package com.camperscrub.skillcraft.skill;

import com.camperscrub.skillcraft.skill.excavation.ExcavationNodes;
import com.camperscrub.skillcraft.skill.mining.MiningNodes;
import com.camperscrub.skillcraft.skill.swordsmanship.SwordsmanshipNodes;
import com.camperscrub.skillcraft.skill.woodcutting.WoodcuttingNodes;
import com.camperscrub.skillcraft.tree.Capstone;
import com.camperscrub.skillcraft.tree.SkillTree;
import com.camperscrub.skillcraft.tree.SkillTrees;
import com.camperscrub.skillcraft.tree.TreeNode;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NodeRefTest {

    private static final Map<Skill, Class<?>> NODE_CLASSES = Map.of(
            Skill.MINING, MiningNodes.class,
            Skill.WOODCUTTING, WoodcuttingNodes.class,
            Skill.EXCAVATION, ExcavationNodes.class,
            Skill.SWORDSMANSHIP, SwordsmanshipNodes.class);

    @Test
    void namesIncludeTheSkill() {
        assertEquals("mining:rich_veins", MiningNodes.RICH_VEINS.key());
        assertEquals("tree.skillcraft.mining.rich_veins", MiningNodes.RICH_VEINS.translationKey());
        assertEquals("tree.skillcraft.mining.rich_veins.desc", MiningNodes.RICH_VEINS.descriptionKey());
        assertEquals(SkillTrees.MINING.translationKey("rich_veins"), MiningNodes.RICH_VEINS.translationKey());
    }

    @Test
    void theSameIdInTwoTreesIsTwoNodes() {
        assertNotEquals(WoodcuttingNodes.MOMENTUM, ExcavationNodes.MOMENTUM);
        assertNotEquals(MiningNodes.MASTERY, SwordsmanshipNodes.MASTERY);
        assertEquals(SharedNodes.quickRecovery(Skill.EXCAVATION), ExcavationNodes.QUICK_RECOVERY);
    }

    @Test
    void requireInRefusesAnotherSkillsNode() {
        assertSame(MiningNodes.DETONATE, MiningNodes.DETONATE.requireIn(Skill.MINING));
        assertThrows(IllegalArgumentException.class, () -> MiningNodes.DETONATE.requireIn(Skill.EXCAVATION));
    }

    /** Every constant in a {@code *Nodes} class is a node or capstone of its own skill's tree. */
    @Test
    void everyConstantIsInItsOwnTree() throws IllegalAccessException {
        for (Map.Entry<Skill, Class<?>> entry : NODE_CLASSES.entrySet()) {
            Set<String> ids = idsIn(SkillTrees.of(entry.getKey()));
            for (NodeRef ref : constantsIn(entry.getValue())) {
                assertEquals(entry.getKey(), ref.skill(), ref.key());
                assertTrue(ids.contains(ref.id()), ref.key());
            }
        }
    }

    /** And every node and capstone has one, so no perk has to spell an id out. */
    @Test
    void everyTreeNodeHasAConstant() throws IllegalAccessException {
        for (Map.Entry<Skill, Class<?>> entry : NODE_CLASSES.entrySet()) {
            Set<String> declared = new HashSet<>();
            constantsIn(entry.getValue()).forEach(ref -> declared.add(ref.id()));
            for (String id : idsIn(SkillTrees.of(entry.getKey()))) {
                assertTrue(declared.contains(id), entry.getKey().id() + ":" + id);
            }
        }
    }

    private static Set<String> idsIn(SkillTree tree) {
        Set<String> ids = new HashSet<>();
        tree.nodes().stream().map(TreeNode::id).forEach(ids::add);
        tree.capstones().stream().map(Capstone::id).forEach(ids::add);
        return ids;
    }

    private static Set<NodeRef> constantsIn(Class<?> nodes) throws IllegalAccessException {
        Set<NodeRef> refs = new HashSet<>();
        for (Field field : nodes.getFields()) {
            if (Modifier.isStatic(field.getModifiers()) && field.getType() == NodeRef.class) {
                refs.add((NodeRef) field.get(null));
            }
        }
        return refs;
    }
}
