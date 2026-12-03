package com.camperscrub.skillcraft.skill.woodcutting;

import com.camperscrub.skillcraft.data.PlacedBlockTracker;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.tree.TreeService;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Woodcutting's level 250 capstone. When a player chops a natural log, the natural leaves around
 * it that lose their support fall within about 2 seconds, with their normal drops. They count as
 * leaves the player broke (with the tool in their hand), so Orchardist and Forager apply.
 *
 * <p>Only leaves that vanilla would decay anyway fall: once the log is gone, vanilla works out
 * each leaf's distance to a log over the next few ticks, and a leaf at the decay distance goes.
 * Leaves still held up by another log stay.
 */
public final class LeafFall {

    /** Most leaves looked at around one chopped log. */
    private static final int SEARCH_CAP = 250;
    /** Leaves further than this (in steps through leaves) from the log aren't looked at. */
    private static final int SEARCH_STEPS = LeavesBlock.DECAY_DISTANCE;
    /** Ticks before the first leaves fall, so vanilla can work out the new distances. */
    private static final int FIRST_DELAY = 8;
    /** Leaves fall spread over this many more ticks. */
    private static final int SPREAD = 32;

    /** A block position in one dimension: the same coordinates in the Nether are a different leaf. */
    private record Spot(ResourceKey<Level> dimension, BlockPos pos) {
    }

    private record Pending(Spot spot, UUID player, long dueTick) {
    }

    private final TreeService trees;
    private final PlacedBlockTracker placedBlocks;
    private final List<Pending> pending = new ArrayList<>(); // server thread only
    private final Set<Spot> queued = new HashSet<>();

    public LeafFall(TreeService trees, PlacedBlockTracker placedBlocks) {
        this.trees = trees;
        this.placedBlocks = placedBlocks;
    }

    public void register() {
        // Swept logs are broken through the player's game mode, so they fire this event too.
        PlayerBlockBreakEvents.AFTER.register(this::onBlockBroken);
        ServerTickEvents.END_SERVER_TICK.register(this::tick);
    }

    private void onBlockBroken(Level level, Player player, BlockPos pos, BlockState state, BlockEntity blockEntity) {
        if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer serverPlayer)
                || player.isCreative() || !state.is(WoodcuttingTags.WOODCUTTING_YIELD)
                || placedBlocks.isPlaced(level, pos)
                || !trees.hasCapstone(serverPlayer, Skill.WOODCUTTING, WoodcuttingNodes.LEAF_FALL)) {
            return;
        }
        long now = serverLevel.getServer().getTickCount();
        for (BlockPos leaf : nearbyLeaves(serverLevel, pos)) {
            Spot spot = new Spot(serverLevel.dimension(), leaf);
            if (queued.add(spot)) {
                long due = now + FIRST_DELAY + serverLevel.getRandom().nextInt(SPREAD);
                pending.add(new Pending(spot, serverPlayer.getUUID(), due));
            }
        }
    }

    /** Natural leaves reachable from the log through other leaves, nearest first. */
    private static List<BlockPos> nearbyLeaves(ServerLevel level, BlockPos log) {
        List<BlockPos> found = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>();
        ArrayDeque<BlockPos> frontier = new ArrayDeque<>();
        ArrayDeque<Integer> steps = new ArrayDeque<>();
        seen.add(log);
        frontier.add(log);
        steps.add(0);
        while (!frontier.isEmpty() && found.size() < SEARCH_CAP) {
            BlockPos at = frontier.poll();
            int step = steps.poll();
            if (step >= SEARCH_STEPS) {
                continue;
            }
            for (Direction direction : Direction.values()) {
                BlockPos next = at.relative(direction);
                if (seen.add(next) && isNaturalLeaf(level.getBlockState(next))) {
                    found.add(next);
                    frontier.add(next);
                    steps.add(step + 1);
                }
            }
        }
        return found;
    }

    private void tick(MinecraftServer server) {
        if (pending.isEmpty()) {
            return;
        }
        long now = server.getTickCount();
        Iterator<Pending> iterator = pending.iterator();
        while (iterator.hasNext()) {
            Pending leaf = iterator.next();
            if (leaf.dueTick() > now) {
                continue;
            }
            iterator.remove();
            queued.remove(leaf.spot());
            ServerLevel level = server.getLevel(leaf.spot().dimension());
            ServerPlayer player = server.getPlayerList().getPlayer(leaf.player());
            if (level != null && level.isLoaded(leaf.spot().pos())) {
                fall(level, leaf.spot().pos(), player);
            }
        }
    }

    /** Drops the leaf as the player broke it, if it has lost its support. */
    private static void fall(ServerLevel level, BlockPos pos, ServerPlayer player) {
        BlockState state = level.getBlockState(pos);
        if (!isNaturalLeaf(state) || !state.hasProperty(LeavesBlock.DISTANCE)
                || state.getValue(LeavesBlock.DISTANCE) < LeavesBlock.DECAY_DISTANCE) {
            return; // gone already, or still held up by a log
        }
        if (player != null && player.level() == level && !player.isCreative()) {
            Block.dropResources(state, level, pos, null, player, player.getMainHandItem());
            level.destroyBlock(pos, false, player);
        } else {
            level.destroyBlock(pos, true); // they left: plain decay drops
        }
    }

    private static boolean isNaturalLeaf(BlockState state) {
        return state.is(BlockTags.LEAVES) && state.hasProperty(LeavesBlock.PERSISTENT)
                && !state.getValue(LeavesBlock.PERSISTENT);
    }
}
