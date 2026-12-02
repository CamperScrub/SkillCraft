package com.camperscrub.skillcraft.skill.woodcutting;

import com.camperscrub.skillcraft.data.PlacedBlockTracker;
import com.camperscrub.skillcraft.perk.ChainBreaker;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.skill.mining.OreSenseScan;
import com.camperscrub.skillcraft.tree.TreeService;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * Woodcutting's Mushroom Logger node: chopping a natural huge mushroom with an axe brings the whole
 * thing down, stem and cap, through the shared {@link ChainBreaker} (normal drops, XP and axe
 * durability for every block). It doesn't need Sweep, and isn't limited by it. Sneak to chop one
 * block at a time.
 */
public final class MushroomLogger {

    private static final int SEARCH_CAP = 200;

    private final TreeService trees;
    private final ChainBreaker chain;
    private final PlacedBlockTracker placedBlocks;

    public MushroomLogger(TreeService trees, ChainBreaker chain, PlacedBlockTracker placedBlocks) {
        this.trees = trees;
        this.chain = chain;
        this.placedBlocks = placedBlocks;
    }

    public void register() {
        PlayerBlockBreakEvents.AFTER.register(this::onBlockBroken);
    }

    private void onBlockBroken(Level level, Player player, BlockPos pos, BlockState state, BlockEntity blockEntity) {
        if (chain.isBreaking() || !(player instanceof ServerPlayer serverPlayer)
                || !(level instanceof ServerLevel serverLevel) || player.isCreative() || player.isShiftKeyDown()
                || !isMushroomPart(state) || !player.getMainHandItem().is(ItemTags.AXES)
                || placedBlocks.isPlaced(level, pos)
                || trees.rank(serverPlayer, Skill.WOODCUTTING, WoodcuttingNodes.MUSHROOM_LOGGER) == 0) {
            return;
        }
        List<BlockPos> mushroom = TreeSearch.connectedLogs(pos, candidate -> candidate.equals(pos)
                || isMushroomPart(serverLevel.getBlockState(candidate)) && !placedBlocks.isPlaced(level, candidate),
                SEARCH_CAP);
        if (!isHugeMushroom(serverLevel, mushroom, pos, state)) {
            return;
        }
        List<BlockPos> rest = mushroom.subList(1, mushroom.size());
        chain.breakAll(serverPlayer, OreSenseScan.nearest(pos, rest, rest.size()), held -> held.is(ItemTags.AXES));
    }

    /** A real huge mushroom has both a stem and a cap. */
    private static boolean isHugeMushroom(ServerLevel level, List<BlockPos> blocks, BlockPos chopped,
                                          BlockState choppedState) {
        boolean stem = false;
        boolean cap = false;
        for (BlockPos pos : blocks) {
            BlockState state = pos.equals(chopped) ? choppedState : level.getBlockState(pos);
            if (state.is(Blocks.MUSHROOM_STEM)) {
                stem = true;
            } else {
                cap = true;
            }
        }
        return stem && cap;
    }

    private static boolean isMushroomPart(BlockState state) {
        return state.is(Blocks.MUSHROOM_STEM) || state.is(Blocks.RED_MUSHROOM_BLOCK)
                || state.is(Blocks.BROWN_MUSHROOM_BLOCK);
    }
}
