package com.camperscrub.skillcraft.data;

import com.camperscrub.skillcraft.skill.Skill;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PlayerTreesTest {

    @Test
    void emptyOwnsNothing() {
        assertEquals(0, PlayerTrees.EMPTY.rank(Skill.MINING, "rich_veins"));
        assertTrue(PlayerTrees.EMPTY.ranks(Skill.MINING).isEmpty());
    }

    @Test
    void withRankReturnsANewObjectAndLeavesTheOldOneAlone() {
        PlayerTrees before = PlayerTrees.EMPTY;
        PlayerTrees after = before.withRank(Skill.MINING, "rich_veins", 2);

        assertEquals(2, after.rank(Skill.MINING, "rich_veins"));
        assertEquals(0, before.rank(Skill.MINING, "rich_veins"));
        assertEquals(0, after.rank(Skill.WOODCUTTING, "rich_veins")); // trees are per skill
    }

    @Test
    void rankZeroIsDropped() {
        PlayerTrees trees = PlayerTrees.EMPTY.withRank(Skill.MINING, "rich_veins", 0);
        assertTrue(trees.ranks().isEmpty());
    }

    @Test
    void clearedOnlyEmptiesOneSkill() {
        PlayerTrees trees = PlayerTrees.EMPTY
                .withRank(Skill.MINING, "rich_veins", 3)
                .withRank(Skill.EXCAVATION, "treasure_sense", 1)
                .cleared(Skill.MINING);

        assertEquals(0, trees.rank(Skill.MINING, "rich_veins"));
        assertEquals(1, trees.rank(Skill.EXCAVATION, "treasure_sense"));
    }

    @Test
    void callerCannotChangeItFromOutside() {
        Map<String, Integer> mining = new HashMap<>(Map.of("rich_veins", 1));
        PlayerTrees trees = new PlayerTrees(Map.of(Skill.MINING, mining));

        mining.put("rich_veins", 5);
        assertEquals(1, trees.rank(Skill.MINING, "rich_veins"));
        assertThrows(UnsupportedOperationException.class, () -> trees.ranks(Skill.MINING).put("x", 1));
    }

    @Test
    void negativeRanksAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> PlayerTrees.EMPTY.withRank(Skill.MINING, "rich_veins", -1));
    }
}
