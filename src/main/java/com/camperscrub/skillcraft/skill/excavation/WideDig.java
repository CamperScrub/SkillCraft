package com.camperscrub.skillcraft.skill.excavation;

import com.camperscrub.skillcraft.ability.AbilityService;
import com.camperscrub.skillcraft.ability.SuperAbility;
import com.camperscrub.skillcraft.data.PlacedBlockTracker;
import com.camperscrub.skillcraft.perk.ChainBreaker;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.skill.mining.TunnelBore;
import com.camperscrub.skillcraft.tree.TreeService;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/**
 * Excavation's level 750 capstone: while Giga Drill Breaker is active, digging a block also digs
 * the 8 around it, in a 3×3 square facing the way the player is looking. Only shovel blocks
 * break, never a block with contents (suspicious sand) or one a player placed. Every block goes
 * through the shared chain, so treasure, XP and Yield apply to each.
 */
public final class WideDig {

    private final AbilityService abilities;
    private final SuperAbility gigaDrillBreaker;
    private final TreeService trees;
    private final ChainBreaker chain;
    private final PlacedBlockTracker placedBlocks;

    public WideDig(AbilityService abilities, SuperAbility gigaDrillBreaker, TreeService trees, ChainBreaker chain,
                   PlacedBlockTracker placedBlocks) {
        this.abilities = abilities;
        this.gigaDrillBreaker = gigaDrillBreaker;
        this.trees = trees;
        this.chain = chain;
        this.placedBlocks = placedBlocks;
    }

    public void register() {
        PlayerBlockBreakEvents.AFTER.register(this::onBlockBroken);
    }

    private void onBlockBroken(Level level, Player player, BlockPos pos, BlockState state, BlockEntity blockEntity) {
        if (chain.isBreaking() || !(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        if (!state.is(BlockTags.MINEABLE_WITH_SHOVEL) || !serverPlayer.getMainHandItem().is(ItemTags.SHOVELS)
                || !abilities.isActive(serverPlayer, gigaDrillBreaker)
                || !trees.hasCapstone(serverPlayer, Skill.EXCAVATION, ExcavationNodes.WIDE_DIG)) {
            return;
        }
        Direction facing = Direction.orderedByNearest(serverPlayer)[0];
        List<BlockPos> around = new ArrayList<>();
        for (Vec3i offset : TunnelBore.ring(facing.getAxis())) {
            BlockPos next = pos.offset(offset);
            BlockState nextState = level.getBlockState(next);
            if (nextState.is(BlockTags.MINEABLE_WITH_SHOVEL) && !nextState.hasBlockEntity()
                    && nextState.getDestroySpeed(level, next) >= 0
                    && !placedBlocks.isPlaced(level, next)) {
                around.add(next);
            }
        }
        chain.breakAll(serverPlayer, around, held -> held.is(ItemTags.SHOVELS));
    }
}
