package com.camperscrub.skillcraft.tree;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VanillaXpTest {

    @Test
    void matchesVanillasTable() {
        assertEquals(7, VanillaXp.toNextLevel(0));
        assertEquals(37, VanillaXp.toNextLevel(15));
        assertEquals(112, VanillaXp.toNextLevel(30));
        assertEquals(352, VanillaXp.totalForLevel(16));
        assertEquals(1395, VanillaXp.totalForLevel(30));
        assertEquals(1395, TreeRules.respecXpCost());
    }

    @Test
    void totalCountsTheBar() {
        assertEquals(1395 + 56, VanillaXp.total(30, 0.5f));
    }

    @Test
    void aHighLevelPlayerLosesFewerThanThirtyLevels() {
        long points = VanillaXp.totalForLevel(50);
        long left = points - TreeRules.respecXpCost();
        int level = 0;
        while (VanillaXp.totalForLevel(level + 1) <= left) {
            level++;
        }
        assertEquals(44, level); // 50 → 44, not 50 → 20
    }
}
