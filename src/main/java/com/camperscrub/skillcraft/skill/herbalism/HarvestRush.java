package com.camperscrub.skillcraft.skill.herbalism;

import com.camperscrub.skillcraft.ability.AbilityService;
import com.camperscrub.skillcraft.ability.SuperAbility;
import com.camperscrub.skillcraft.perk.AbilityExtender;
import com.camperscrub.skillcraft.tree.TreeService;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Harvest Rush: every crop you harvest during Verdant Surge adds a little time to it, up to a cap. */
public final class HarvestRush {

    private final AbilityExtender extender;

    public HarvestRush(AbilityService abilities, SuperAbility surge, TreeService trees) {
        this.extender = new AbilityExtender(abilities, surge, trees, HerbalismNodes.HARVEST_RUSH,
                HerbalismNodes::harvestRushTicksPerCrop, HerbalismNodes::harvestRushMaxTicks);
    }

    public void register() {
        PlayerBlockBreakEvents.AFTER.register(this::onBlockBroken);
    }

    private void onBlockBroken(Level level, Player player, BlockPos pos, BlockState state, BlockEntity blockEntity) {
        if (player instanceof ServerPlayer serverPlayer && Crops.isRipeCrop(state)) {
            extender.extend(serverPlayer);
        }
    }
}
