package com.camperscrub.skillcraft.skill.mining;

import com.camperscrub.skillcraft.proc.LevelChance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.*;

class UltimineTest {

    private static final BlockPos ORIGIN = new BlockPos(0, 64, 0);
    private static final Predicate<BlockPos> ANYTHING = pos -> true;

    private static List<BlockPos> run(UltimineShape shape, Direction face, int limit) {
        return shape.blocks(ORIGIN, face, Direction.NORTH, limit, ANYTHING, ANYTHING);
    }

    @Test
    void everyShapeStartsAtTheOriginAndRespectsTheLimit() {
        for (UltimineShape shape : UltimineShape.values()) {
            for (int limit : new int[]{1, 8, 16, 64}) {
                List<BlockPos> blocks = run(shape, Direction.NORTH, limit);
                assertEquals(ORIGIN, blocks.getFirst(), shape.name());
                assertTrue(blocks.size() <= limit, shape + " at " + limit);
                assertEquals(blocks.size(), new HashSet<>(blocks).size(), shape + " has repeats");
            }
        }
    }

    @Test
    void smallTunnelIsAStraightLineIntoTheWall() {
        List<BlockPos> blocks = run(UltimineShape.SMALL_TUNNEL, Direction.NORTH, 4);
        // Hit the north face, so the tunnel goes south, into the block
        assertEquals(List.of(ORIGIN, ORIGIN.south(), ORIGIN.south(2), ORIGIN.south(3)), blocks);
    }

    @Test
    void squaresCoverTheFaceYouHit() {
        assertEquals(9, run(UltimineShape.SMALL_SQUARE, Direction.NORTH, 64).size());
        assertEquals(25, run(UltimineShape.LARGE_SQUARE, Direction.UP, 64).size());
        assertTrue(run(UltimineShape.SMALL_SQUARE, Direction.UP, 64).stream().allMatch(pos -> pos.getY() == 64),
                "hitting the top gives a flat square");
        assertTrue(run(UltimineShape.SMALL_SQUARE, Direction.EAST, 64).stream().allMatch(pos -> pos.getX() == 0),
                "hitting a side gives an upright square");
    }

    @Test
    void largeTunnelFillsEachLayerBeforeGoingDeeper() {
        List<BlockPos> blocks = run(UltimineShape.LARGE_TUNNEL, Direction.NORTH, 18);
        assertEquals(18, blocks.size());
        assertEquals(9, blocks.stream().filter(pos -> pos.getZ() == 0).count());
        assertEquals(9, blocks.stream().filter(pos -> pos.getZ() == 1).count());
    }

    @Test
    void miningTunnelIsTwoTall() {
        List<BlockPos> blocks = run(UltimineShape.MINING_TUNNEL, Direction.NORTH, 6);
        assertEquals(6, blocks.size());
        assertTrue(blocks.contains(ORIGIN.above()));
        assertTrue(blocks.contains(ORIGIN.south(2).above()));
    }

    @Test
    void staircasesDescendAndClimb() {
        List<BlockPos> down = run(UltimineShape.STAIRCASE_DOWN, Direction.NORTH, 6);
        assertTrue(down.contains(ORIGIN.south(2).below(2)));
        List<BlockPos> up = run(UltimineShape.STAIRCASE_UP, Direction.NORTH, 6);
        assertTrue(up.contains(ORIGIN.south(2).above(2)));
    }

    @Test
    void staircaseUsesTheFacingWhenYouHitTheFloor() {
        List<BlockPos> blocks = UltimineShape.STAIRCASE_DOWN.blocks(ORIGIN, Direction.UP, Direction.EAST, 6, ANYTHING, ANYTHING);
        assertTrue(blocks.contains(ORIGIN.east(2).below(2)));
    }

    @Test
    void unbreakableBlocksAreSkippedButDontStopTheShape() {
        Predicate<BlockPos> noAirAtOneDeep = pos -> !pos.equals(ORIGIN.south());
        List<BlockPos> blocks = UltimineShape.SMALL_TUNNEL.blocks(ORIGIN, Direction.NORTH, Direction.NORTH, 3,
                noAirAtOneDeep, ANYTHING);
        assertEquals(List.of(ORIGIN, ORIGIN.south(2), ORIGIN.south(3)), blocks);
    }

    @Test
    void shapelessFollowsConnectedBlocksOfTheSameKind() {
        Predicate<BlockPos> vein = pos -> pos.equals(ORIGIN.east()) || pos.equals(ORIGIN.east(2))
                || pos.equals(ORIGIN.east(5));
        List<BlockPos> blocks = UltimineShape.SHAPELESS.blocks(ORIGIN, Direction.NORTH, Direction.NORTH, 8, ANYTHING, vein);
        assertEquals(3, blocks.size(), "the block five away isn't connected");
    }

    @Test
    void shapesWrapAround() {
        assertEquals(UltimineShape.SHAPELESS, UltimineShape.STAIRCASE_UP.next(1));
        assertEquals(UltimineShape.STAIRCASE_UP, UltimineShape.SHAPELESS.next(-1));
        assertEquals(UltimineShape.byIndex(3), UltimineShape.byIndex(3 + UltimineShape.values().length));
        assertNotNull(UltimineShape.byIndex(-1));
    }

    @Test
    void eachShapeHasAName() {
        for (UltimineShape shape : UltimineShape.values()) {
            assertTrue(shape.translationKey().startsWith("skillcraft.ultimine.shape."));
        }
    }

    @Test
    void motherlodeChanceRisesEvenlyFromTenToTwentyFivePercent() {
        assertEquals(0.10, LevelChance.between(250, 250, 1000, 0.10, 0.25), 1e-9);
        assertEquals(0.175, LevelChance.between(625, 250, 1000, 0.10, 0.25), 1e-9);
        assertEquals(0.25, LevelChance.between(1000, 250, 1000, 0.10, 0.25), 1e-9);
        assertEquals(0.10, LevelChance.between(100, 250, 1000, 0.10, 0.25), 1e-9, "never below the start");
    }

    @Test
    void blockLimitStartsAtEightAndWiderReachAddsEightPerRankUpToSixtyFour() {
        assertEquals(8, Ultimine.blockLimit(0));
        assertEquals(16, Ultimine.blockLimit(1));
        assertEquals(64, Ultimine.blockLimit(7));
    }
}
