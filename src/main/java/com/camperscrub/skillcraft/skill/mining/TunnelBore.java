package com.camperscrub.skillcraft.skill.mining;

import com.camperscrub.skillcraft.ability.AbilityService;
import com.camperscrub.skillcraft.ability.SuperAbility;
import com.camperscrub.skillcraft.data.PlacedBlockTracker;
import com.camperscrub.skillcraft.perk.ChainBreaker;
import com.camperscrub.skillcraft.skill.Skill;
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
 * Mining's level 750 capstone: while Super Breaker is active, mining a block also breaks the 8
 * around it, in a 3×3 square facing the way the player is looking. Only pickaxe blocks break, never
 * a block with contents (a chest, a furnace) or one a player placed.
 */
public final class TunnelBore {

    private final AbilityService abilities;
    private final SuperAbility superBreaker;
    private final TreeService trees;
    private final ChainBreaker chain;
    private final PlacedBlockTracker placedBlocks;

    public TunnelBore(AbilityService abilities, SuperAbility superBreaker, TreeService trees, ChainBreaker chain,
                      PlacedBlockTracker placedBlocks) {
        this.abilities = abilities;
        this.superBreaker = superBreaker;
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
        if (!state.is(BlockTags.MINEABLE_WITH_PICKAXE) || !serverPlayer.getMainHandItem().is(ItemTags.PICKAXES)
                || !abilities.isActive(serverPlayer, superBreaker)
                || !trees.hasCapstone(serverPlayer, Skill.MINING, MiningNodes.TUNNEL_BORE)) {
            return;
        }
        Direction facing = Direction.orderedByNearest(serverPlayer)[0];
        List<BlockPos> around = new ArrayList<>();
        for (Vec3i offset : ring(facing.getAxis())) {
            BlockPos next = pos.offset(offset);
            BlockState nextState = level.getBlockState(next);
            if (nextState.is(BlockTags.MINEABLE_WITH_PICKAXE) && !nextState.hasBlockEntity()
                    && nextState.getDestroySpeed(level, next) >= 0 // never unbreakable blocks
                    && !placedBlocks.isPlaced(level, next)) {
                around.add(next);
            }
        }
        chain.breakAll(serverPlayer, around, held -> held.is(ItemTags.PICKAXES));
    }

    /**
     * The 8 offsets around a block in the square across {@code axis}: looking along X it's the
     * Y–Z square, looking down (Y) it's the X–Z floor. Pure logic.
     */
    public static List<Vec3i> ring(Direction.Axis axis) {
        List<Vec3i> offsets = new ArrayList<>(8);
        for (int a = -1; a <= 1; a++) {
            for (int b = -1; b <= 1; b++) {
                if (a == 0 && b == 0) {
                    continue;
                }
                offsets.add(switch (axis) {
                    case X -> new Vec3i(0, a, b);
                    case Y -> new Vec3i(a, 0, b);
                    case Z -> new Vec3i(a, b, 0);
                });
            }
        }
        return offsets;
    }
}
