package com.camperscrub.skillcraft.skill.woodcutting;

import com.camperscrub.skillcraft.data.PlacedBlockTracker;
import com.camperscrub.skillcraft.perk.ChainBreaker;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.skill.mining.OreSenseScan;
import com.camperscrub.skillcraft.tree.TreeService;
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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Woodcutting's level 400 passive and the tree nodes built on it. When a player chops a natural
 * log of a real tree with an axe, the nearest connected logs break too, up to their Sweep (plus
 * Wider Sweep). Forest Walker carries any Sweep left over into trees close by.
 *
 * <p>It also notices when a player brings a whole tree down, by hand or with Sweep, and tells the
 * {@link TreeFelledListener}s (Replanter, Golden Harvest).
 *
 * <p>Swept logs break through the shared {@link ChainBreaker}, exactly as if the player had chopped
 * each one: they give normal XP and Yield, cost axe durability (Unbreaking applies), respect spawn
 * protection, and fire the usual events. {@link #isSweeping()} is true meanwhile, for Timber!.
 */
public final class SweepHandler {

    /** Most logs looked at in one search, to keep huge trees cheap. */
    private static final int SEARCH_CAP = 200;
    /** Most extra trees Forest Walker moves on to from one chop. */
    private static final int MAX_EXTRA_TREES = 8;
    /** How close natural leaves must be to a lone last log for its tree to count as felled. */
    private static final int LAST_LOG_LEAF_REACH = 2;

    private final SkillLevels levels;
    private final TreeService trees;
    private final ChainBreaker chain;
    private final PlacedBlockTracker placedBlocks;
    private final List<TreeFelledListener> felledListeners;
    private boolean sweeping;
    /** True while Hurl breaks a log, so Sweep runs even if the player is sneaking. */
    private boolean hurling;

    public SweepHandler(SkillLevels levels, TreeService trees, ChainBreaker chain, PlacedBlockTracker placedBlocks,
                        List<TreeFelledListener> felledListeners) {
        this.levels = levels;
        this.trees = trees;
        this.chain = chain;
        this.placedBlocks = placedBlocks;
        this.felledListeners = List.copyOf(felledListeners);
    }

    public void register() {
        PlayerBlockBreakEvents.AFTER.register(this::onBlockBroken);
    }

    /** True while Sweep or Forest Walker is breaking logs. */
    public boolean isSweeping() {
        return sweeping;
    }

    /** The logs a player's chop sweeps: their Sweep plus Wider Sweep, or 0 before Sweep unlocks. Pure logic. */
    public static int sweepLogs(int level, int widerSweepRank) {
        int base = Sweep.logsAtLevel(level);
        return base == 0 ? 0 : base + widerSweepRank * WoodcuttingNodes.widerSweepLogs();
    }

    /**
     * Breaks {@code pos} as the player and sweeps the tree from it, even if they're sneaking. Used
     * by Hurl, so every Woodcutting effect applies to the thrown axe's tree.
     *
     * @return true if the log broke
     */
    public boolean chopFrom(ServerPlayer player, BlockPos pos) {
        hurling = true;
        try {
            return player.gameMode.destroyBlock(pos);
        } finally {
            hurling = false;
        }
    }

    private void onBlockBroken(Level level, Player player, BlockPos pos, BlockState state, BlockEntity blockEntity) {
        if (chain.isBreaking() || !(player instanceof ServerPlayer serverPlayer)
                || !(level instanceof ServerLevel serverLevel) || player.isCreative()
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

        int budget = 0;
        if (player.getMainHandItem().is(ItemTags.AXES) && (hurling || !player.isShiftKeyDown())) {
            budget = sweepLogs(levels.level(player, Skill.WOODCUTTING),
                    trees.rank(serverPlayer, Skill.WOODCUTTING, WoodcuttingNodes.WIDER_SWEEP));
        }
        Block choppedBlock = state.getBlock();
        FelledTree felled = describe(serverLevel, tree, pos, choppedBlock);

        List<BlockPos> swept = new ArrayList<>();
        if (budget > 0) {
            List<BlockPos> others = tree.subList(1, tree.size()); // everything but the chopped log
            List<BlockPos> toBreak = OreSenseScan.nearest(pos, others, budget);
            budget -= sweep(serverPlayer, toBreak);
            swept.addAll(toBreak);
        }
        if (isGone(serverLevel, tree, pos)) {
            announceFelled(serverPlayer, serverLevel, felled);
            if (budget > 0 && trees.hasCapstone(serverPlayer, Skill.WOODCUTTING, WoodcuttingNodes.FOREST_WALKER)) {
                swept.addAll(walkOn(serverPlayer, serverLevel, tree, budget));
            }
        }
        if (!swept.isEmpty()) {
            leafBurst(serverLevel, swept);
        }
    }

    /**
     * Forest Walker: fells the nearest trees within reach of the one just felled, one after another,
     * until the Sweep left over runs out.
     *
     * @return every log it broke
     */
    private List<BlockPos> walkOn(ServerPlayer player, ServerLevel level, List<BlockPos> felled, int budget) {
        Set<BlockPos> done = new HashSet<>(felled);
        List<BlockPos> fallen = new ArrayList<>(felled);
        List<BlockPos> broken = new ArrayList<>();
        for (int i = 0; i < MAX_EXTRA_TREES && budget > 0 && player.getMainHandItem().is(ItemTags.AXES); i++) {
            BlockPos next = nearestLogWithin(level, fallen, done, WoodcuttingNodes.forestWalkerReach());
            if (next == null) {
                break;
            }
            List<BlockPos> tree = TreeSearch.connectedLogs(next, candidate -> isNaturalLog(level, candidate), SEARCH_CAP);
            done.addAll(tree);
            if (!touchesNaturalLeaves(level, tree)) {
                continue; // a stray log, not a tree
            }
            BlockState firstState = level.getBlockState(tree.getFirst());
            FelledTree felledTree = describe(level, tree, null, firstState.getBlock());
            List<BlockPos> toBreak = OreSenseScan.nearest(next, tree, budget);
            budget -= sweep(player, toBreak);
            broken.addAll(toBreak);
            fallen.addAll(toBreak);
            if (isGone(level, tree, null)) {
                announceFelled(player, level, felledTree);
            }
        }
        return broken;
    }

    /** The natural log nearest the first fallen one that is within {@code reach} of any fallen log, or null. */
    private BlockPos nearestLogWithin(ServerLevel level, List<BlockPos> fallen, Set<BlockPos> skip, int reach) {
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE, maxZ = Integer.MIN_VALUE;
        for (BlockPos pos : fallen) {
            minX = Math.min(minX, pos.getX());
            minY = Math.min(minY, pos.getY());
            minZ = Math.min(minZ, pos.getZ());
            maxX = Math.max(maxX, pos.getX());
            maxY = Math.max(maxY, pos.getY());
            maxZ = Math.max(maxZ, pos.getZ());
        }
        BlockPos origin = fallen.getFirst();
        BlockPos best = null;
        double bestDistance = Double.MAX_VALUE;
        int reachSqr = reach * reach;
        for (BlockPos pos : BlockPos.betweenClosed(minX - reach, minY - reach, minZ - reach,
                maxX + reach, maxY + reach, maxZ + reach)) {
            if (skip.contains(pos) || !isNaturalLog(level, pos)) {
                continue;
            }
            double distance = pos.distSqr(origin);
            if (distance >= bestDistance || !withinReach(pos, fallen, reachSqr)) {
                continue;
            }
            best = pos.immutable();
            bestDistance = distance;
        }
        return best;
    }

    private static boolean withinReach(BlockPos pos, List<BlockPos> fallen, int reachSqr) {
        for (BlockPos log : fallen) {
            if (pos.distSqr(log) <= reachSqr) {
                return true;
            }
        }
        return false;
    }

    /** Breaks the logs through the chain, as the player. Returns how many broke. */
    private int sweep(ServerPlayer player, List<BlockPos> logs) {
        sweeping = true;
        try {
            return chain.breakAll(player, logs, held -> held.is(ItemTags.AXES));
        } finally {
            sweeping = false;
        }
    }

    /**
     * True if none of the tree's logs are left. A tree too big to search fully never counts.
     * {@code alreadyGone} is a position known to be broken (the chopped log), or null.
     */
    private boolean isGone(ServerLevel level, List<BlockPos> tree, BlockPos alreadyGone) {
        if (tree.size() >= SEARCH_CAP) {
            return false;
        }
        for (BlockPos log : tree) {
            if (!log.equals(alreadyGone) && level.getBlockState(log).is(WoodcuttingTags.WOODCUTTING_YIELD)) {
                return false;
            }
        }
        // A lone last log (a stump chopped after its canopy) only counts with natural leaves nearby.
        return tree.size() > 1 || nearNaturalLeaves(level, tree.getFirst());
    }

    /** Where a tree's lowest and highest logs are, worked out before any of it breaks. */
    private static FelledTree describe(ServerLevel level, List<BlockPos> tree, BlockPos chopped, Block choppedBlock) {
        BlockPos base = Collections.min(tree, Comparator.comparingInt(BlockPos::getY));
        BlockPos top = Collections.max(tree, Comparator.comparingInt(BlockPos::getY));
        Block baseBlock = base.equals(chopped) ? choppedBlock : level.getBlockState(base).getBlock();
        return new FelledTree(base, baseBlock, top);
    }

    private void announceFelled(ServerPlayer player, ServerLevel level, FelledTree tree) {
        for (TreeFelledListener listener : felledListeners) {
            listener.onFelled(player, level, tree);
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
                if (isNaturalLeaf(level, log.relative(direction))) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean nearNaturalLeaves(ServerLevel level, BlockPos pos) {
        int reach = LAST_LOG_LEAF_REACH;
        for (BlockPos near : BlockPos.betweenClosed(pos.offset(-reach, -reach, -reach), pos.offset(reach, reach, reach))) {
            if (isNaturalLeaf(level, near)) {
                return true;
            }
        }
        return false;
    }

    private boolean isNaturalLeaf(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.is(BlockTags.LEAVES) && state.hasProperty(LeavesBlock.PERSISTENT)
                && !state.getValue(LeavesBlock.PERSISTENT)) {
            return true;
        }
        return state.is(BlockTags.WART_BLOCKS) && !placedBlocks.isPlaced(level, pos);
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
