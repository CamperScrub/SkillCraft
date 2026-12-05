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
        assertEquals(10, rules.pointsAvailable(mining, Map.of(), 70));
        assertEquals(10 - 15, rules.pointsAvailable(mining, Map.of("rich_veins", 5), 70));
    }

    @Test
    void firstNodeOfABranchNeedsItsGateAndOneRanksWorthOfPoints() {
        // The first nodes open at level 30, exactly when the first 3 points are there to buy them.
        assertEquals(BuyResult.LEVEL_TOO_LOW, rules.check(mining, Map.of(), 29, "wider_reach"));
        assertEquals(BuyResult.OK, rules.check(mining, Map.of(), 30, "wider_reach"));
        assertEquals(BuyResult.NEEDS_PARENT, rules.check(mining, Map.of(), 30, "rich_veins"));
    }

    @Test
    void unknownNode() {
        assertEquals(BuyResult.UNKNOWN_NODE, rules.check(mining, Map.of(), 1000, "nope"));
    }

    @Test
    void maxRank() {
        assertEquals(BuyResult.MAX_RANK, rules.check(mining, Map.of("wider_reach", 7), 1000, "wider_reach"));
        assertEquals(BuyResult.OK, rules.check(mining, Map.of("wider_reach", 6), 1000, "wider_reach"));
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
        // Level 30 earns 4 points; Wider Reach costs 1 a rank, so the fifth rank can't be bought.
        assertEquals(BuyResult.OK, rules.check(mining, Map.of("wider_reach", 3), 30, "wider_reach"));
        assertEquals(BuyResult.NOT_ENOUGH_POINTS, rules.check(mining, Map.of("wider_reach", 4), 30, "wider_reach"));
    }

    @Test
    void levelIsCheckedBeforeParentAndPoints() {
        assertEquals(BuyResult.LEVEL_TOO_LOW, rules.check(mining, Map.of(), 0, "gem_sense"));
    }

    @Test
    void aMaxedPlayerCanOwnTheWholeTree() {
        assertEquals(mining.totalCost(), new SkillPointRules().pointsAt(1000));
    }
}
