package com.camperscrub.skillcraft.skill.mining;

import net.minecraft.core.BlockPos;

import java.util.HashSet;
import java.util.Set;

/**
 * Works out the outline of a group of blocks: only the edges on the outside of the shape, not
 * the lines between blocks that sit flat against each other. Ore Sense draws this so a vein of
 * eight diamonds shows as one shape instead of eight boxes.
 */
public final class VeinOutline {

    /**
     * One block-length edge, from one block corner to the next. Corners use block coordinates:
     * the corner at (x, y, z) is the lower corner of the block at (x, y, z).
     */
    public record Edge(BlockPos from, BlockPos to) {
    }

    private static final int[][] AXES = {{1, 0, 0}, {0, 1, 0}, {0, 0, 1}};

    private VeinOutline() {
    }

    /**
     * Should the edge between a block and its neighbours be drawn?
     *
     * <p>Every block edge is shared by four block spaces: the block itself, one neighbour on each
     * side of the edge ({@code side1}, {@code side2}) and the one diagonally across
     * ({@code diagonal}). Whether the edge is part of the outline depends on which of the other
     * three are filled:
     * <ul>
     *   <li>none: a sticking-out corner, so draw it;</li>
     *   <li>exactly one side: the two blocks form a flat surface here, so don't;</li>
     *   <li>only the diagonal: two blocks touch at this edge, so draw it;</li>
     *   <li>two of the three: an inside corner, so draw it;</li>
     *   <li>all three: the edge is buried inside the vein, so don't.</li>
     * </ul>
     *
     * <p>EXERCISE. Return the right answer for all eight combinations. It fits on one line:
     * work out the two "don't draw" cases and return the opposite.
     */
    public static boolean isOutlineEdge(boolean side1, boolean side2, boolean diagonal) {
        boolean flat = side1 != side2 && !diagonal;
        boolean buried = side1 && side2 && diagonal;
        return !(flat || buried);
    }

    /** Every outline edge of {@code blocks}, each once. */
    public static Set<Edge> edges(Set<BlockPos> blocks) {
        Set<Edge> edges = new HashSet<>();
        for (BlockPos block : blocks) {
            for (int a = 0; a < 3; a++) {
                int[] along = AXES[a];
                int[] u = AXES[(a + 1) % 3]; // the two directions across this edge
                int[] v = AXES[(a + 2) % 3];
                // Each block has four edges along each axis, one at each combination of sides.
                for (int su = 0; su <= 1; su++) {
                    for (int sv = 0; sv <= 1; sv++) {
                        int du = su == 1 ? 1 : -1;
                        int dv = sv == 1 ? 1 : -1;
                        BlockPos side1 = block.offset(u[0] * du, u[1] * du, u[2] * du);
                        BlockPos side2 = block.offset(v[0] * dv, v[1] * dv, v[2] * dv);
                        BlockPos diagonal = side1.offset(v[0] * dv, v[1] * dv, v[2] * dv);
                        if (isOutlineEdge(blocks.contains(side1), blocks.contains(side2), blocks.contains(diagonal))) {
                            BlockPos from = block.offset(u[0] * su + v[0] * sv, u[1] * su + v[1] * sv, u[2] * su + v[2] * sv);
                            // Always stored low corner first, so a shared edge is only added once.
                            edges.add(new Edge(from, from.offset(along[0], along[1], along[2])));
                        }
                    }
                }
            }
        }
        return edges;
    }
}