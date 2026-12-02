package com.camperscrub.skillcraft.tree;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class TreeRulesTest {

    private final TreeRules rules = new TreeRules(new SkillPointRules());
    private final SkillTree mining = SkillTrees.MINING;

    @Test
    void pointsSpentAddsRanksTimesCost() {
        assertEquals(0, rules.pointsSpent(mining, Map.of()));
        assertEquals(6 + 5, rules.pointsSpent(mining, Map.of("rich_veins", 2, "gem_sense", 1)));
    }

    @Test
    void unknownNodesAndExtraRanksAreRefunded() {
        assertEquals(0, rules.pointsSpent(mining, Map.of("renamed_node", 3)));
        assertEquals(15, rules.pointsSpent(mining, Map.of("rich_veins", 9))); // max is 5 ranks
    }

    @Test
    void pointsAvailableCanGoNegativeAfterALevelDrop() {
        assertEquals(10, rules.pointsAvailable(mining, Map.of(), 100));
        assertEquals(10 - 15, rules.pointsAvailable(mining, Map.of("rich_veins", 5), 100));
    }

    @Test
    void firstNodeOfABranchNeedsItsGateAndOneRanksWorthOfPoints() {
        assertEquals(BuyResult.LEVEL_TOO_LOW, rules.check(mining, Map.of(), 24, "rich_veins"));
        // Level 25 has only 2 points and a rank costs 3, so the first rank comes at level 30.
        assertEquals(BuyResult.NOT_ENOUGH_POINTS, rules.check(mining, Map.of(), 25, "rich_veins"));
        assertEquals(BuyResult.OK, rules.check(mining, Map.of(), 30, "rich_veins"));
    }

    @Test
    void unknownNode() {
        assertEquals(BuyResult.UNKNOWN_NODE, rules.check(mining, Map.of(), 1000, "nope"));
    }

    @Test
    void maxRank() {
        assertEquals(BuyResult.MAX_RANK, rules.check(mining, Map.of("rich_veins", 5), 1000, "rich_veins"));
        assertEquals(BuyResult.OK, rules.check(mining, Map.of("rich_veins", 4), 1000, "rich_veins"));
    }

    @Test
    void needsTheNodeAbove() {
        assertEquals(BuyResult.NEEDS_PARENT, rules.check(mining, Map.of(), 1000, "gem_sense"));
        assertEquals(BuyResult.OK, rules.check(mining, Map.of("rich_veins", 1), 1000, "gem_sense"));
    }

    @Test
    void eitherOrLocksTheOtherSide() {
        Map<String, Integer> ranks = Map.of("rich_veins", 1, "gem_sense", 1, "smelters_touch", 1);
        assertEquals(BuyResult.LOCKED_BY_CHOICE, rules.check(mining, ranks, 1000, "magnetism"));
        assertEquals(BuyResult.MAX_RANK, rules.check(mining, ranks, 1000, "smelters_touch"));
    }

    @Test
    void eitherSideOfAChoiceCountsAsOwned() {
        assertTrue(rules.owned(mining, Map.of("magnetism", 1), "smelters_touch"));
        assertTrue(rules.owned(mining, Map.of("magnetism", 1), "magnetism"));
        assertFalse(rules.owned(mining, Map.of(), "magnetism"));
    }

    @Test
    void notEnoughPoints() {
        // Level 30 earns 3 points; one rank of Rich Veins costs 3, so the second can't be bought.
        assertEquals(BuyResult.OK, rules.check(mining, Map.of(), 30, "rich_veins"));
        assertEquals(BuyResult.NOT_ENOUGH_POINTS, rules.check(mining, Map.of("rich_veins", 1), 30, "rich_veins"));
    }

    @Test
    void levelIsCheckedBeforeParentAndPoints() {
        assertEquals(BuyResult.LEVEL_TOO_LOW, rules.check(mining, Map.of(), 0, "gem_sense"));
    }

    @Test
    void aMaxedPlayerOwnsTwoThirdsOfATree() {
        double owned = new SkillPointRules().pointsAt(1000) / (double) mining.totalCost();
        assertEquals(2.0 / 3, owned, 0.001);
    }
}
