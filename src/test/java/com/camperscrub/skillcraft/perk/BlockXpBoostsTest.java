package com.camperscrub.skillcraft.perk;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BlockXpBoostsTest {

    @Test
    void wholeResultsNeedNoRounding() {
        assertEquals(6, BlockXpBoosts.scale(5, 1.2, 0.99));
        assertEquals(3, BlockXpBoosts.scale(3, 1.0, 0.0));
    }

    @Test
    void leftoversRoundUpByChance() {
        // Spelunker at max: 1 XP × 1.6 is 2 with a 60% chance, otherwise 1.
        assertEquals(2, BlockXpBoosts.scale(1, 1.6, 0.59));
        assertEquals(1, BlockXpBoosts.scale(1, 1.6, 0.61));
    }

    @Test
    void zeroStaysZero() {
        assertEquals(0, BlockXpBoosts.scale(0, 1.6, 0.0));
    }

    @Test
    void nothingChangesWhenNoPlayerIsBreaking() {
        assertEquals(4, BlockXpBoosts.apply(4, () -> 0.0));
    }
}
