package com.camperscrub.skillcraft.skill.herbalism;

import com.camperscrub.skillcraft.ability.AbilityService;
import com.camperscrub.skillcraft.ability.SuperAbility;
import com.camperscrub.skillcraft.perk.ChainBreaker;
import com.camperscrub.skillcraft.tree.TreeService;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/**
 * Verdant Surge's Broad Strokes: while it's active, every ripe crop you break also takes the ripe
 * crops right around it (a 3×3 patch, wider with Wider Strokes), each broken as if you'd broken it
 * yourself. Crops a patch takes never start patches. Reap's patches are {@link Harvester}'s job.
 */
public final class BroadStrokes {

    private final AbilityService abilities;
    private final SuperAbility surge;
    private final TreeService trees;
    private final ChainBreaker chain;
    private final Harvester harvester;

    public BroadStrokes(AbilityService abilities, SuperAbility surge, TreeService trees, ChainBreaker chain,
                        Harvester harvester) {
        this.abilities = abilities;
        this.surge = surge;
        this.trees = trees;
        this.chain = chain;
        this.harvester = harvester;
    }

    public void register() {
        PlayerBlockBreakEvents.AFTER.register(this::onBlockBroken);
    }

    /** The ripe crops in a square of {@code radius} blocks round {@code centre}, same height, not counting the centre. */
    public static List<BlockPos> ripeCropsAround(Level level, BlockPos centre, int radius) {
        List<BlockPos> found = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(centre.offset(-radius, 0, -radius), centre.offset(radius, 0, radius))) {
            if (!pos.equals(centre) && Crops.isRipeCrop(level.getBlockState(pos))) {
                found.add(pos.immutable());
            }
        }
        return found;
    }

    private void onBlockBroken(Level level, Player player, BlockPos pos, BlockState state, BlockEntity blockEntity) {
        if (!(player instanceof ServerPlayer serverPlayer) || chain.isBreaking() || harvester.isHarvesting()
                || !Crops.isRipeCrop(state) || !abilities.isActive(serverPlayer, surge)) {
            return;
        }
        int radius = HerbalismNodes.patchRadius(trees.rank(serverPlayer, HerbalismNodes.WIDER_STROKES));
        chain.breakAll(serverPlayer, ripeCropsAround(level, pos, radius),
                stack -> stack.is(ItemTags.HOES));
    }
}
