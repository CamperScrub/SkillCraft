package com.camperscrub.skillcraft.skill.excavation;

import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.tree.TreeService;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import java.util.Set;

/**
 * Excavation's Path Maker node: right-clicking the top of a grass block (or dirt, podzol and the
 * other blocks a shovel flattens) makes a 3×3 path instead of one block. Sneak to make just one.
 * Vanilla flattens the middle block as usual; this does the 8 around it on the same layer, each
 * costing 1 shovel durability like the middle one.
 */
public final class PathMaker {

    /** What a shovel turns into a path in vanilla. */
    private static final Set<Block> FLATTENABLE = Set.of(Blocks.GRASS_BLOCK, Blocks.DIRT, Blocks.PODZOL,
            Blocks.COARSE_DIRT, Blocks.MYCELIUM, Blocks.ROOTED_DIRT);

    private final TreeService trees;

    public PathMaker(TreeService trees) {
        this.trees = trees;
    }

    public void register() {
        UseBlockCallback.EVENT.register(this::onUseBlock);
    }

    private InteractionResult onUseBlock(Player player, Level level, InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer serverPlayer)
                || player.isSpectator() || player.isShiftKeyDown() || !held.is(ItemTags.SHOVELS)
                || hit.getDirection() == Direction.DOWN
                || !canFlatten(level, hit.getBlockPos())
                || trees.rank(serverPlayer, Skill.EXCAVATION, ExcavationNodes.PATH_MAKER) == 0) {
            return InteractionResult.PASS;
        }
        BlockPos centre = hit.getBlockPos();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                BlockPos pos = centre.offset(dx, 0, dz);
                if ((dx != 0 || dz != 0) && canFlatten(serverLevel, pos) && !held.isEmpty()) {
                    serverLevel.setBlockAndUpdate(pos, Blocks.DIRT_PATH.defaultBlockState());
                    held.hurtAndBreak(1, serverPlayer, hand);
                }
            }
        }
        return InteractionResult.PASS; // vanilla flattens the middle block and plays the sound
    }

    private static boolean canFlatten(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return FLATTENABLE.contains(state.getBlock()) && level.getBlockState(pos.above()).isAir();
    }
}
