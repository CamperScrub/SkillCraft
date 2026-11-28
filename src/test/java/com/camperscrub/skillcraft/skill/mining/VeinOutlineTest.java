package com.camperscrub.skillcraft.skill.mining;

import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class VeinOutlineTest {

    private static final BlockPos ORIGIN = new BlockPos(0, 0, 0);

    @Test
    void drawsSticksOutCornersTouchingBlocksAndInsideCorners() {
        assertTrue(VeinOutline.isOutlineEdge(false, false, false), "corner sticking out");
        assertTrue(VeinOutline.isOutlineEdge(false, false, true), "two blocks touching at the edge");
        assertTrue(VeinOutline.isOutlineEdge(true, true, false), "inside corner");
        assertTrue(VeinOutline.isOutlineEdge(true, false, true), "inside corner");
        assertTrue(VeinOutline.isOutlineEdge(false, true, true), "inside corner");
    }

    @Test
    void skipsFlatSurfacesAndBuriedEdges() {
        assertFalse(VeinOutline.isOutlineEdge(true, false, false), "flat surface");
        assertFalse(VeinOutline.isOutlineEdge(false, true, false), "flat surface");
        assertFalse(VeinOutline.isOutlineEdge(true, true, true), "buried inside the vein");
    }

    @Test
    void aSingleOreIsAPlainBox() {
        assertEquals(12, VeinOutline.edges(Set.of(ORIGIN)).size());
    }

    @Test
    void twoOresInARowAreOneLongBox() {
        Set<VeinOutline.Edge> edges = VeinOutline.edges(Set.of(ORIGIN, ORIGIN.east()));
        assertEquals(16, edges.size()); // 4 long edges of 2 segments, plus both ends
        // The line where the two blocks meet isn't drawn.
        assertFalse(edges.contains(new VeinOutline.Edge(new BlockPos(1, 0, 0), new BlockPos(1, 1, 0))));
    }

    @Test
    void aTwoByTwoByTwoClumpIsOneBigCube() {
        Set<BlockPos> cube = Set.of(
                new BlockPos(0, 0, 0), new BlockPos(1, 0, 0), new BlockPos(0, 1, 0), new BlockPos(1, 1, 0),
                new BlockPos(0, 0, 1), new BlockPos(1, 0, 1), new BlockPos(0, 1, 1), new BlockPos(1, 1, 1));
        assertEquals(24, VeinOutline.edges(cube).size()); // 12 edges, each 2 blocks long
    }

    @Test
    void anLShapeHasItsInsideCorner() {
        Set<BlockPos> lShape = Set.of(ORIGIN, ORIGIN.east(), ORIGIN.south());
        assertEquals(22, VeinOutline.edges(lShape).size());
    }

    @Test
    void diagonalOresShareTheirTouchingEdge() {
        Set<BlockPos> diagonal = Set.of(ORIGIN, new BlockPos(1, 1, 0));
        assertEquals(23, VeinOutline.edges(diagonal).size()); // 12 + 12, with the shared edge once
    }
}
