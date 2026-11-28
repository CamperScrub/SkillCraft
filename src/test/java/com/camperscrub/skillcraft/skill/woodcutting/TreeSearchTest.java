package com.camperscrub.skillcraft.skill.woodcutting;

import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class TreeSearchTest {

    private static final BlockPos BASE = new BlockPos(0, 64, 0);

    /** A straight trunk 5 logs tall above BASE. */
    private static Set<BlockPos> trunk(int height) {
        Set<BlockPos> logs = new HashSet<>();
        for (int y = 0; y < height; y++) {
            logs.add(BASE.above(y));
        }
        return logs;
    }

    @Test
    void findsTheWholeTrunk() {
        Set<BlockPos> logs = trunk(5);
        List<BlockPos> found = TreeSearch.connectedLogs(BASE, logs::contains, 200);
        assertEquals(5, found.size());
        assertEquals(logs, new HashSet<>(found));
    }

    @Test
    void theChoppedLogComesFirst() {
        Set<BlockPos> logs = trunk(5);
        BlockPos middle = BASE.above(2);
        assertEquals(middle, TreeSearch.connectedLogs(middle, logs::contains, 200).getFirst());
    }

    @Test
    void followsDiagonalBranches() {
        Set<BlockPos> logs = trunk(3);
        BlockPos branch = BASE.above(3).east().north(); // touches the top log only at a corner
        logs.add(branch);
        assertTrue(TreeSearch.connectedLogs(BASE, logs::contains, 200).contains(branch));
    }

    @Test
    void doesNotJumpGaps() {
        Set<BlockPos> logs = trunk(3);
        BlockPos otherTree = BASE.east(3);
        logs.add(otherTree);
        assertFalse(TreeSearch.connectedLogs(BASE, logs::contains, 200).contains(otherTree));
    }

    @Test
    void stopsAtTheCap() {
        assertEquals(10, TreeSearch.connectedLogs(BASE, trunk(50)::contains, 10).size());
    }

    @Test
    void countsEachLogOnce() {
        // A 2x2 trunk: every log touches every other, so a careless search would add them twice.
        Set<BlockPos> logs = new HashSet<>();
        for (int y = 0; y < 4; y++) {
            logs.add(BASE.above(y));
            logs.add(BASE.above(y).east());
            logs.add(BASE.above(y).south());
            logs.add(BASE.above(y).east().south());
        }
        List<BlockPos> found = TreeSearch.connectedLogs(BASE, logs::contains, 200);
        assertEquals(16, found.size());
        assertEquals(16, new HashSet<>(found).size());
    }
}
