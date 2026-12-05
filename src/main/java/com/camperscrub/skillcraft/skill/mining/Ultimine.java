package com.camperscrub.skillcraft.skill.mining;

import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.data.PlacedBlockTracker;
import com.camperscrub.skillcraft.perk.ChainBreaker;
import com.camperscrub.skillcraft.tree.TreeService;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.Optional;

/**
 * Ultimine, open from level 0: mine any block a pickaxe mines while holding the Ultimine key (`)
 * and the blocks in the chosen {@link UltimineShape} break with it, up to a block limit that
 * Wider Reach raises. Each one is broken by {@link ChainBreaker}, exactly as if mined by hand, so
 * it costs the pickaxe its normal durability.
 */
public final class Ultimine {

    /** Most blocks broken at once, counting the one mined, for a player with {@code widerReachRank} ranks. */
    public static int blockLimit(int widerReachRank) {
        var mining = Config.get().mining;
        return mining.ultimineBaseBlocks + mining.ultimineBlocksPerRank * Math.max(0, widerReachRank);
    }

    private final TreeService trees;
    private final UltimineSelections selections;
    private final ChainBreaker chain;
    private final PlacedBlockTracker placedBlocks;
    private boolean breaking;

    public Ultimine(TreeService trees, UltimineSelections selections, ChainBreaker chain, PlacedBlockTracker placedBlocks) {
        this.trees = trees;
        this.selections = selections;
        this.chain = chain;
        this.placedBlocks = placedBlocks;
    }

    /** True while Ultimine is breaking the extra blocks (not the one the player mined). */
    public boolean isBreaking() {
        return breaking;
    }

    public void register() {
        PlayerBlockBreakEvents.AFTER.register(this::onBlockBroken);
    }

    private void onBlockBroken(Level level, Player player, BlockPos pos, BlockState state, BlockEntity blockEntity) {
        if (chain.isBreaking() || !(player instanceof ServerPlayer serverPlayer)
                || !(level instanceof ServerLevel serverLevel) || serverPlayer.isCreative()
                || !serverPlayer.getMainHandItem().is(ItemTags.PICKAXES)
                || !state.is(BlockTags.MINEABLE_WITH_PICKAXE)
                // The mark is still there: PlacedBlockCleanup forgets it at the end of the tick.
                || placedBlocks.isPlaced(level, pos)) {
            return;
        }
        Optional<UltimineSelections.Selection> selection = selections.of(serverPlayer);
        if (selection.isEmpty()) {
            return;
        }
        int limit = blockLimit(trees.rank(serverPlayer, MiningNodes.WIDER_REACH));
        Block mined = state.getBlock();
        List<BlockPos> blocks = selection.get().shape().blocks(pos, selection.get().face(),
                serverPlayer.getDirection(), limit,
                candidate -> canBreak(serverLevel, serverPlayer, candidate),
                candidate -> serverLevel.getBlockState(candidate).is(mined) && canBreak(serverLevel, serverPlayer, candidate));
        breaking = true;
        try {
            chain.breakAll(serverPlayer, blocks.subList(1, blocks.size()), held -> held.is(ItemTags.PICKAXES));
        } finally {
            breaking = false;
        }
    }

    /** A block Ultimine may take: natural, pickaxe-mineable, breakable, and one this pickaxe drops items from. */
    private boolean canBreak(ServerLevel level, ServerPlayer player, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return !state.isAir() && state.is(BlockTags.MINEABLE_WITH_PICKAXE) && !state.hasBlockEntity()
                && state.getDestroySpeed(level, pos) >= 0 && player.getMainHandItem().isCorrectToolForDrops(state)
                && !placedBlocks.isPlaced(level, pos);
    }
}
