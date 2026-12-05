package com.camperscrub.skillcraft.skill.mining;

import com.camperscrub.skillcraft.drops.ConnectedBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

/**
 * The patterns Ultimine can break. Pure logic: the server uses it to decide what to break and the
 * client uses it to draw the preview, so the two always agree.
 *
 * <p>"Depth" is straight into the block that was hit (opposite its face). "Across" is the flat
 * square on that face.
 */
public enum UltimineShape {
    /** Connected blocks of the same kind, in any direction. */
    SHAPELESS("shapeless"),
    /** A straight line into the wall. */
    SMALL_TUNNEL("small_tunnel"),
    /** A 3×3 bore into the wall. */
    LARGE_TUNNEL("large_tunnel"),
    /** A 3×3 patch on the face. */
    SMALL_SQUARE("small_square"),
    /** A 5×5 patch on the face. */
    LARGE_SQUARE("large_square"),
    /** One wide and two tall, into the wall: room to walk through. */
    MINING_TUNNEL("mining_tunnel"),
    /** Steps going down and forwards, two tall. */
    STAIRCASE_DOWN("staircase_down"),
    /** Steps going up and forwards, two tall. */
    STAIRCASE_UP("staircase_up");

    private static final UltimineShape[] ALL = values();

    private final String id;

    UltimineShape(String id) {
        this.id = id;
    }

    public String translationKey() {
        return "skillcraft.ultimine.shape." + id;
    }

    /** The shape {@code steps} along in the list, wrapping round either way. */
    public UltimineShape next(int steps) {
        return byIndex(ordinal() + steps);
    }

    /** Any number maps to a shape: it wraps, so a bad value from the network is harmless. */
    public static UltimineShape byIndex(int index) {
        return ALL[Math.floorMod(index, ALL.length)];
    }

    /**
     * The blocks to break, {@code origin} first, at most {@code limit} of them counting the origin.
     *
     * @param origin    the block that was mined (it is always included, and never tested)
     * @param face      the face of it the player hit
     * @param facing    the way the player faces horizontally, for shapes that need a direction when the face is
     *                  the top or bottom
     * @param breakable whether a block other than the origin may be broken
     * @param sameBlock whether a block is the same kind as the origin (Shapeless only)
     */
    public List<BlockPos> blocks(BlockPos origin, Direction face, Direction facing, int limit,
                                 Predicate<BlockPos> breakable, Predicate<BlockPos> sameBlock) {
        if (limit < 1) {
            return List.of();
        }
        if (this == SHAPELESS) {
            return ConnectedBlocks.find(origin, pos -> pos.equals(origin) || sameBlock.test(pos), limit);
        }
        Set<BlockPos> chosen = new LinkedHashSet<>();
        chosen.add(origin);
        for (BlockPos candidate : candidates(origin, face, facing, limit)) {
            if (chosen.size() >= limit) {
                break;
            }
            if (!candidate.equals(origin) && breakable.test(candidate)) {
                chosen.add(candidate);
            }
        }
        return new ArrayList<>(chosen);
    }

    /** Positions to try, best first. Some may be air or unbreakable: the caller filters them. */
    private List<BlockPos> candidates(BlockPos origin, Direction face, Direction facing, int limit) {
        Direction depth = face.getOpposite();
        // Gaps (caves, ores of the wrong kind) don't end a tunnel, so look twice as far as the limit.
        int reach = limit * 2;
        List<BlockPos> out = new ArrayList<>();
        switch (this) {
            case SMALL_TUNNEL -> {
                for (int i = 0; i < reach; i++) {
                    out.add(origin.relative(depth, i));
                }
            }
            case LARGE_TUNNEL -> {
                for (int i = 0; i < reach; i++) {
                    for (int[] cell : square(1)) {
                        out.add(across(origin.relative(depth, i), face, cell[0], cell[1]));
                    }
                }
            }
            case SMALL_SQUARE -> {
                for (int[] cell : square(1)) {
                    out.add(across(origin, face, cell[0], cell[1]));
                }
            }
            case LARGE_SQUARE -> {
                for (int[] cell : square(2)) {
                    out.add(across(origin, face, cell[0], cell[1]));
                }
            }
            case MINING_TUNNEL -> {
                Direction tall = face.getAxis() == Direction.Axis.Y ? facing : Direction.UP;
                for (int i = 0; i < reach; i++) {
                    BlockPos step = origin.relative(depth, i);
                    out.add(step);
                    out.add(step.relative(tall));
                }
            }
            case STAIRCASE_DOWN, STAIRCASE_UP -> {
                Direction forward = face.getAxis() == Direction.Axis.Y ? facing : depth;
                int rise = this == STAIRCASE_UP ? 1 : -1;
                for (int i = 0; i < reach; i++) {
                    BlockPos step = origin.relative(forward, i).above(rise * i);
                    out.add(step);
                    out.add(step.above());
                }
            }
            default -> throw new IllegalStateException("handled before: " + this);
        }
        return out;
    }

    /** The cells of a square {@code radius} out from the middle, middle first, then outwards. */
    private static List<int[]> square(int radius) {
        List<int[]> cells = new ArrayList<>();
        for (int a = -radius; a <= radius; a++) {
            for (int b = -radius; b <= radius; b++) {
                cells.add(new int[]{a, b});
            }
        }
        cells.sort(Comparator.comparingInt((int[] cell) -> cell[0] * cell[0] + cell[1] * cell[1])
                .thenComparingInt(cell -> cell[0]).thenComparingInt(cell -> cell[1]));
        return cells;
    }

    /** {@code pos} moved {@code a} and {@code b} blocks along the two axes of the square across {@code face}. */
    private static BlockPos across(BlockPos pos, Direction face, int a, int b) {
        return switch (face.getAxis()) {
            case X -> pos.offset(0, a, b);
            case Y -> pos.offset(a, 0, b);
            case Z -> pos.offset(a, b, 0);
        };
    }
}
