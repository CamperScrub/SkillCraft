package com.camperscrub.skillcraft.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * The block shapes perks work on (balls, craters, 3×3 rings, spheres to scan) and the order they
 * break or show them in. Shared by every skill, so no skill reaches into another's package for
 * geometry. Everything except {@link #lookedAt} is pure logic.
 */
public final class BlockShapes {

    private BlockShapes() {
    }

    /**
     * Every position within {@code radius} of {@code centre} (a slightly rounded ball, so the
     * faces aren't single blocks), nearest first. Detonate's blast.
     */
    public static List<BlockPos> ball(BlockPos centre, int radius) {
        double limit = (radius + 0.5) * (radius + 0.5);
        List<BlockPos> positions = new ArrayList<>();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (dx * dx + dy * dy + dz * dz <= limit) {
                        positions.add(centre.offset(dx, dy, dz));
                    }
                }
            }
        }
        positions.sort(Comparator.comparingDouble(pos -> pos.distSqr(centre)));
        return positions;
    }

    /**
     * A crater: a disc {@code radius} blocks across (slightly rounded) on the target's layer and
     * the {@code depth - 1} layers below it, top layer first and nearest first within each layer.
     * Ground Pound's dig.
     */
    public static List<BlockPos> crater(BlockPos centre, int radius, int depth) {
        double limit = (radius + 0.5) * (radius + 0.5);
        List<BlockPos> positions = new ArrayList<>();
        for (int dy = 0; dy > -depth; dy--) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (dx * dx + dz * dz <= limit) {
                        positions.add(centre.offset(dx, dy, dz));
                    }
                }
            }
        }
        positions.sort(Comparator.comparingInt((BlockPos pos) -> -pos.getY())
                .thenComparingDouble(pos -> pos.distSqr(centre)));
        return positions;
    }

    /**
     * The 8 offsets around a block in the square across {@code axis}: looking along X it's the
     * Y–Z square, looking down (Y) it's the X–Z floor. Tunnel Bore and Wide Dig.
     */
    public static List<Vec3i> ring(Direction.Axis axis) {
        List<Vec3i> offsets = new ArrayList<>(8);
        for (int a = -1; a <= 1; a++) {
            for (int b = -1; b <= 1; b++) {
                if (a == 0 && b == 0) {
                    continue;
                }
                offsets.add(switch (axis) {
                    case X -> new Vec3i(0, a, b);
                    case Y -> new Vec3i(a, 0, b);
                    case Z -> new Vec3i(a, b, 0);
                });
            }
        }
        return offsets;
    }

    /** The 8 positions around {@code pos} in the square across {@code axis} (see {@link #ring}). */
    public static List<BlockPos> around(BlockPos pos, Direction.Axis axis) {
        return ring(axis).stream().map(pos::offset).toList();
    }

    /**
     * Every position within {@code radius} of {@code centre} that {@code matches}, nearest first,
     * at most {@code max} of them. Ore Sense and Dowsing scan with this.
     */
    public static List<BlockPos> sphereScan(BlockPos centre, int radius, Predicate<BlockPos> matches, int max) {
        List<BlockPos> found = new ArrayList<>();
        double limit = (double) radius * radius;
        for (BlockPos pos : BlockPos.betweenClosed(centre.offset(-radius, -radius, -radius),
                centre.offset(radius, radius, radius))) {
            if (pos.distSqr(centre) <= limit && matches.test(pos)) {
                found.add(pos.immutable()); // betweenClosed reuses one mutable position
            }
        }
        return nearest(centre, found, max);
    }

    /**
     * The {@code max} positions in {@code positions} closest to {@code centre}, closest first.
     * Returns all of them (still sorted) if there are {@code max} or fewer. {@code positions}
     * itself isn't changed: the caller owns that list.
     */
    public static List<BlockPos> nearest(BlockPos centre, List<BlockPos> positions, int max) {
        return positions.stream()
                .sorted(Comparator.comparingDouble(pos -> pos.distSqr(centre)))
                .limit(max)
                .toList();
    }

    /** The block the player is looking at within {@code range}, if any. */
    public static Optional<BlockPos> lookedAt(ServerPlayer player, double range) {
        HitResult hit = player.pick(range, 1.0f, false);
        return hit instanceof BlockHitResult blockHit && hit.getType() == HitResult.Type.BLOCK
                ? Optional.of(blockHit.getBlockPos()) : Optional.empty();
    }
}
