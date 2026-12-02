package com.camperscrub.skillcraft.drops;

import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ConnectedBlocksTest {

    private static final BlockPos START = new BlockPos(0, 0, 0);

    @Test
    void findsADiagonalVeinAndPutsTheStartFirst() {
        Set<BlockPos> vein = Set.of(START, new BlockPos(1, 1, 0), new BlockPos(2, 2, 1));
        List<BlockPos> found = ConnectedBlocks.find(START, vein::contains, 32);

        assertEquals(START, found.getFirst());
        assertEquals(vein, new HashSet<>(found));
    }

    @Test
    void stopsAtTheCapKeepingTheNearest() {
        // A straight line of 10 ores; a cap of 4 keeps the 4 closest to the start.
        Set<BlockPos> line = new HashSet<>();
        for (int x = 0; x < 10; x++) {
            line.add(new BlockPos(x, 0, 0));
        }
        List<BlockPos> found = ConnectedBlocks.find(START, line::contains, 4);

        assertEquals(List.of(START, new BlockPos(1, 0, 0), new BlockPos(2, 0, 0), new BlockPos(3, 0, 0)), found);
    }

    @Test
    void doesNotJumpAGap() {
        Set<BlockPos> twoClumps = Set.of(START, new BlockPos(1, 0, 0), new BlockPos(3, 0, 0));
        assertEquals(2, ConnectedBlocks.find(START, twoClumps::contains, 32).size());
    }
}
