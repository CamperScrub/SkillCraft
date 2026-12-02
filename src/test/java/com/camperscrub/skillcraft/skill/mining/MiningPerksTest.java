package com.camperscrub.skillcraft.skill.mining;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MiningPerksTest {

    @Test
    void tunnelBoreRingIsEightBlocksAcrossTheLookDirection() {
        for (Direction.Axis axis : Direction.Axis.values()) {
            List<Vec3i> ring = TunnelBore.ring(axis);
            assertEquals(8, ring.size(), axis.name());
            assertEquals(8, new HashSet<>(ring).size(), "no repeats");
            for (Vec3i offset : ring) {
                assertEquals(0, axis.choose(offset.getX(), offset.getY(), offset.getZ()),
                        "looking along " + axis + ", the ring stays in the square across it");
            }
        }
    }

    @Test
    void lookingDownBoresAFlatFloor() {
        assertTrue(TunnelBore.ring(Direction.Axis.Y).stream().allMatch(offset -> offset.getY() == 0));
    }

    @Test
    void detonateBallIsRoundAndNearestFirst() {
        BlockPos centre = new BlockPos(10, 64, 10);
        List<BlockPos> ball = Detonate.ball(centre, Detonate.RADIUS);

        assertEquals(centre, ball.getFirst());
        assertTrue(ball.contains(centre.offset(3, 0, 0)), "reaches 3 blocks along an axis");
        assertFalse(ball.contains(centre.offset(3, 3, 3)), "but not the cube's corners");
        assertTrue(ball.size() > 100 && ball.size() < 343, "a ball, not a 7×7×7 cube: " + ball.size());
        for (int i = 1; i < ball.size(); i++) {
            assertTrue(ball.get(i - 1).distSqr(centre) <= ball.get(i).distSqr(centre));
        }
    }

    @Test
    void overdriveAddsHalfASecondUpToTenSeconds() {
        assertEquals(10, Overdrive.ticksToAdd(0));
        assertEquals(10, Overdrive.ticksToAdd(190));
        assertEquals(5, Overdrive.ticksToAdd(195)); // only what's left of the 10 seconds
        assertEquals(0, Overdrive.ticksToAdd(200));
    }
}
