package com.camperscrub.skillcraft.skill.woodcutting;

import com.camperscrub.skillcraft.data.PlacedBlockTracker;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.skill.mining.OreSenseScan;
import com.camperscrub.skillcraft.xp.SkillLevels;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Woodcutting's level 400 passive. When a player chops a natural log with an axe, the nearest
 * connected logs of the same tree break too, up to their Sweep.
 *
 * <p>Swept logs are broken through the player's own game mode, exactly as if they had chopped
 * each one: they give normal XP and Yield, cost axe durability (Unbreaking applies), respect spawn
 * protection, and fire the usual events.
 */
public final class SweepHandler {

    /** Most logs looked at in one search, to keep huge trees cheap. */
    private static final int SEARCH_CAP = 200;

    private final SkillLevels levels;
    private final PlacedBlockTracker placedBlocks;
    /** True while this handler is breaking logs itself, so those breaks don't start sweeps of their own. */
    private boolean sweeping;

    public SweepHandler(SkillLevels levels, PlacedBlockTracker placedBlocks) {
        this.levels = levels;
        this.placedBlocks = placedBlocks;
    }

    public void register() {
        PlayerBlockBreakEvents.AFTER.register(this::onBlockBroken);
    }

    private void onBlockBroken(Level level, Player player, BlockPos pos, BlockState state, BlockEntity blockEntity) {
        if (sweeping || !(player instanceof ServerPlayer serverPlayer) || !(level instanceof ServerLevel serverLevel)) {
            return;
        }
        int sweep = Sweep.logsAtLevel(levels.level(player, Skill.WOODCUTTING));
        if (sweep == 0 || player.isCreative() || player.isShiftKeyDown()
                || !player.getMainHandItem().is(ItemTags.AXES)
                || !state.is(WoodcuttingTags.WOODCUTTING_YIELD)
                // The mark is still there: PlacedBlockCleanup forgets it at the end of the tick.
                || placedBlocks.isPlaced(level, pos)) {
            return;
        }

        // The chopped log is already gone, so search from it as if it were still a log.
        List<BlockPos> tree = TreeSearch.connectedLogs(pos,
                candidate -> candidate.equals(pos) || isNaturalLog(serverLevel, candidate), SEARCH_CAP);
        if (!touchesNaturalLeaves(serverLevel, tree)) {
            return; // not a real tree, so only the chopped log breaks
        }
        List<BlockPos> others = tree.subList(1, tree.size()); // everything but the chopped log
        List<BlockPos> toBreak = OreSenseScan.nearest(pos, others, sweep);

        sweeping = true;
        try {
            for (BlockPos log : toBreak) {
                if (!serverPlayer.getMainHandItem().is(ItemTags.AXES)) {
                    break; // the axe broke
                }
                serverPlayer.gameMode.destroyBlock(log);
            }
        } finally {
            sweeping = false;
        }

        if (!toBreak.isEmpty()) {
            leafBurst(serverLevel, toBreak);
        }
    }

    /** A log the search may follow: in the Woodcutting tag, not placed, and not part of a generated structure. */
    private boolean isNaturalLog(ServerLevel level, BlockPos pos) {
        return level.getBlockState(pos).is(WoodcuttingTags.WOODCUTTING_YIELD)
                && !placedBlocks.isPlaced(level, pos)
                // A village house or mansion room touching a tree must not be felled with it.
                && !level.structureManager().getStructureWithPieceAt(pos, structure -> true).isValid();
    }

    /**
     * True if any log has natural leaves on one of its six faces. Natural means leaves that decay on
     * their own, plus Nether wart blocks a player didn't place (crimson and warped fungi use those
     * instead of leaves). This also recognises trees grown before SkillCraft was installed.
     */
    private boolean touchesNaturalLeaves(ServerLevel level, List<BlockPos> logs) {
        for (BlockPos log : logs) {
            for (Direction direction : Direction.values()) {
                BlockPos next = log.relative(direction);
                BlockState neighbour = level.getBlockState(next);
                if (neighbour.is(BlockTags.LEAVES) && neighbour.hasProperty(LeavesBlock.PERSISTENT)
                        && !neighbour.getValue(LeavesBlock.PERSISTENT)) {
                    return true;
                }
                if (neighbour.is(BlockTags.WART_BLOCKS) && !placedBlocks.isPlaced(level, next)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Leaves shaken loose from the top of the felled tree, in the biome's leaf colour, with a rustle. */
    private static void leafBurst(ServerLevel level, List<BlockPos> logs) {
        BlockPos top = Collections.max(logs, Comparator.comparingInt(BlockPos::getY));
        Vec3 centre = Vec3.atCenterOf(top).add(0, 1, 0);
        int colour = 0xFF000000 | level.getBiome(top).value().getFoliageColor();
        level.sendParticles(ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, colour),
                centre.x, centre.y, centre.z, 30, 1.5, 0.8, 1.5, 0);
        level.playSound(null, centre.x, centre.y, centre.z, SoundEvents.AZALEA_LEAVES_BREAK, SoundSource.BLOCKS,
                1.0f, 0.8f);
    }
}