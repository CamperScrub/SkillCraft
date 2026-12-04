package com.camperscrub.skillcraft.skill.herbalism;

import com.camperscrub.skillcraft.feedback.ActionBar;
import com.camperscrub.skillcraft.feedback.PlayerEffects;
import com.camperscrub.skillcraft.proc.ProcKey;
import com.camperscrub.skillcraft.proc.ProcRoller;
import com.camperscrub.skillcraft.tree.TreeService;
import com.camperscrub.skillcraft.yield.YieldSource;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Herbalism's level 500 capstone: a 5% chance that a harvest drops 5× the produce. It's +400
 * Yield on that one harvest, rolled with the same pseudo-random counter as every other proc.
 */
public final class BumperCrop implements YieldSource {

    private static final ProcKey KEY = new ProcKey("bumper_crop", "harvest");

    private final TreeService trees;
    private final ProcRoller procs;
    private final ActionBar actionBar;

    public BumperCrop(TreeService trees, ProcRoller procs, ActionBar actionBar) {
        this.trees = trees;
        this.procs = procs;
        this.actionBar = actionBar;
    }

    @Override
    public double yieldFor(ServerPlayer player, BlockState state) {
        if (!state.is(HerbalismTags.YIELD) || !Crops.isHarvestable(state)
                || !trees.hasCapstone(player, HerbalismNodes.BUMPER_CROP)
                || !procs.roll(player.getUUID(), KEY, HerbalismNodes.bumperCropChance())) {
            return 0;
        }
        actionBar.show(player, Component.translatable("skillcraft.herbalism.bumper_crop").withStyle(ChatFormatting.GOLD));
        PlayerEffects.soundAround(player, SoundEvents.AMETHYST_BLOCK_CHIME, 1.0f, 1.2f);
        return HerbalismNodes.bumperCropYield();
    }
}
