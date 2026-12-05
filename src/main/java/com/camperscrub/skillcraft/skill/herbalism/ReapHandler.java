package com.camperscrub.skillcraft.skill.herbalism;

import com.camperscrub.skillcraft.ability.AbilityService;
import com.camperscrub.skillcraft.ability.SuperAbility;
import com.camperscrub.skillcraft.tree.TreeService;
import com.camperscrub.skillcraft.util.Players;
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
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AttachedStemBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import java.util.List;

/**
 * Herbalism's right-click: Reap (a hoe on a ripe crop harvests and replants it), Wide Reap, Broad
 * Strokes' patch while Verdant Surge runs, Green Fingers (the top of a cane, a melon off its
 * stem), and picking berries so they earn XP and Yield. Everything else is vanilla. The client
 * does nothing here, so a success is {@code SUCCESS_SERVER}: that makes the server send the arm
 * swing (plain {@code SUCCESS} leaves the swing to the client, which never saw the harvest).
 */
public final class ReapHandler {

    private final Harvester harvester;
    private final AbilityService abilities;
    private final SuperAbility surge;
    private final TreeService trees;

    public ReapHandler(Harvester harvester, AbilityService abilities, SuperAbility surge, TreeService trees) {
        this.harvester = harvester;
        this.abilities = abilities;
        this.surge = surge;
        this.trees = trees;
    }

    public void register() {
        UseBlockCallback.EVENT.register(this::onUse);
    }

    private InteractionResult onUse(Player player, Level level, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide() || hand != InteractionHand.MAIN_HAND || player.isSpectator() || player.isCreative()
                || !(player instanceof ServerPlayer serverPlayer) || Players.isFake(serverPlayer)) {
            return InteractionResult.PASS;
        }
        ServerLevel serverLevel = (ServerLevel) level;
        BlockPos pos = hit.getBlockPos();
        BlockState state = level.getBlockState(pos);
        ItemStack held = player.getMainHandItem();

        // Berries can be picked with anything in hand (bone meal still grows them).
        boolean berries = state.is(Blocks.SWEET_BERRY_BUSH) || state.is(HerbalismTags.YIELD) && isGlowBerries(state);
        if (berries && !held.is(Items.BONE_MEAL) && !held.is(ItemTags.HOES)) {
            return harvester.harvest(serverPlayer, serverLevel, pos) ? InteractionResult.SUCCESS_SERVER : InteractionResult.PASS;
        }
        if (!held.is(ItemTags.HOES)) {
            return InteractionResult.PASS;
        }
        if (Crops.isRipeCrop(state) || berries && Crops.isHarvestable(state)) {
            return reap(serverPlayer, serverLevel, pos, state) ? InteractionResult.SUCCESS_SERVER : InteractionResult.PASS;
        }
        if (trees.hasCapstone(serverPlayer, HerbalismNodes.GREEN_FINGERS)) {
            return greenFingers(serverPlayer, serverLevel, pos, state)
                    ? InteractionResult.SUCCESS_SERVER : InteractionResult.PASS;
        }
        return InteractionResult.PASS;
    }

    private static boolean isGlowBerries(BlockState state) {
        return state.is(Blocks.CAVE_VINES) || state.is(Blocks.CAVE_VINES_PLANT);
    }

    private boolean reap(ServerPlayer player, ServerLevel level, BlockPos pos, BlockState state) {
        abilities.onStartBreaking(player, state); // harvesting a ripe crop starts a readied Verdant Surge
        int radius = 0;
        if (abilities.isActive(player, surge)) {
            radius = HerbalismNodes.patchRadius(trees.rank(player, HerbalismNodes.WIDER_STROKES));
        } else if (trees.rank(player, HerbalismNodes.WIDE_REAP) > 0) {
            radius = HerbalismNodes.patchRadius(0);
        }
        boolean harvested = harvester.harvest(player, level, pos);
        if (harvested && radius > 0) {
            for (BlockPos around : BroadStrokes.ripeCropsAround(level, pos, radius)) {
                harvester.harvest(player, level, around);
            }
        }
        return harvested;
    }

    /** Green Fingers: the top of a plant that grows in a column, or a melon or pumpkin still on its stem. */
    private boolean greenFingers(ServerPlayer player, ServerLevel level, BlockPos pos, BlockState state) {
        if (state.is(HerbalismTags.STACKED)) {
            BlockPos top = pos;
            while (level.getBlockState(top.above()).is(HerbalismTags.STACKED)) {
                top = top.above();
            }
            // The base stays: only a column more than one block tall has a top to take.
            return level.getBlockState(top.below()).is(HerbalismTags.STACKED) && harvester.pick(player, level, top);
        }
        if (state.is(HerbalismTags.GOURDS) && isOnStem(level, pos)) {
            return harvester.pick(player, level, pos);
        }
        return false;
    }

    private static boolean isOnStem(Level level, BlockPos pos) {
        for (Direction side : List.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)) {
            BlockState stem = level.getBlockState(pos.relative(side));
            if ((stem.is(Blocks.ATTACHED_MELON_STEM) || stem.is(Blocks.ATTACHED_PUMPKIN_STEM))
                    && stem.getValue(AttachedStemBlock.FACING) == side.getOpposite()) {
                return true;
            }
        }
        return false;
    }
}
