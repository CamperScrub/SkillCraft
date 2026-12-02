package com.camperscrub.skillcraft.skill.mining;

import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.data.PlacedBlockTracker;
import com.camperscrub.skillcraft.drops.ConnectedBlocks;
import com.camperscrub.skillcraft.perk.ChainBreaker;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.tree.TreeService;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * Mining's level 250 capstone. Mining a natural ore with a pickaxe while holding the Vein Miner key
 * (~) breaks up to 32 connected ores of the same type at once. Each one is broken by
 * {@link ChainBreaker}, so it counts exactly as if mined by hand.
 */
public final class VeinMiner {

    /** Most ores broken at once, including the one mined. */
    public static int maxOres() {
        return Config.get().mining.veinMinerMaxOres;
    }

    private final TreeService trees;
    private final VeinMinerKeys keys;
    private final ChainBreaker chain;
    private final PlacedBlockTracker placedBlocks;

    public VeinMiner(TreeService trees, VeinMinerKeys keys, ChainBreaker chain, PlacedBlockTracker placedBlocks) {
        this.trees = trees;
        this.keys = keys;
        this.chain = chain;
        this.placedBlocks = placedBlocks;
    }

    public void register() {
        PlayerBlockBreakEvents.AFTER.register(this::onBlockBroken);
    }

    private void onBlockBroken(Level level, Player player, BlockPos pos, BlockState state, BlockEntity blockEntity) {
        if (chain.isBreaking() || !(player instanceof ServerPlayer serverPlayer)
                || !(level instanceof ServerLevel serverLevel)) {
            return;
        }
        if (serverPlayer.isCreative() || !keys.isHeld(serverPlayer)
                || !serverPlayer.getMainHandItem().is(ItemTags.PICKAXES)
                || !state.is(MiningTags.MINING_YIELD)
                // The mark is still there: PlacedBlockCleanup forgets it at the end of the tick.
                || placedBlocks.isPlaced(level, pos)
                || !trees.hasCapstone(serverPlayer, Skill.MINING, MiningNodes.VEIN_MINER)) {
            return;
        }
        Block ore = state.getBlock();
        // The mined ore is already gone, so search from it as if it were still there.
        List<BlockPos> vein = ConnectedBlocks.find(pos, candidate -> candidate.equals(pos)
                || (serverLevel.getBlockState(candidate).is(ore) && !placedBlocks.isPlaced(serverLevel, candidate)),
                maxOres());
        chain.breakAll(serverPlayer, vein.subList(1, vein.size()), held -> held.is(ItemTags.PICKAXES));
    }
}
