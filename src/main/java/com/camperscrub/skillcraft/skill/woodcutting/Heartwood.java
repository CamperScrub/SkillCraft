package com.camperscrub.skillcraft.skill.woodcutting;

import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.feedback.ActionBar;
import com.camperscrub.skillcraft.feedback.PlayerEffects;
import com.camperscrub.skillcraft.proc.LevelChance;
import com.camperscrub.skillcraft.proc.ProcKey;
import com.camperscrub.skillcraft.proc.ProcRoller;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.tree.SkillTrees;
import com.camperscrub.skillcraft.tree.TreeService;
import com.camperscrub.skillcraft.yield.YieldSource;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Woodcutting's level 250 capstone: each log that Sweep brings down for you has a chance to drop
 * double (not the one you chopped). The chance is 10% at level 250, rising evenly to 25% at level
 * 1000. It is +100 Yield on that one break, rolled with the same counter as every other proc.
 */
public final class Heartwood implements YieldSource {

    private static final int MAX_LEVEL = 1000;
    private static final ProcKey KEY = new ProcKey("heartwood", "log");

    private final TreeService trees;
    private final SweepHandler sweep;
    private final ProcRoller procs;
    private final ActionBar actionBar;

    public Heartwood(TreeService trees, SweepHandler sweep, ProcRoller procs, ActionBar actionBar) {
        this.trees = trees;
        this.sweep = sweep;
        this.procs = procs;
        this.actionBar = actionBar;
    }

    @Override
    public double yieldFor(ServerPlayer player, BlockState state) {
        if (!sweep.isSweeping() || !state.is(WoodcuttingTags.WOODCUTTING_YIELD)
                || !trees.hasCapstone(player, WoodcuttingNodes.HEARTWOOD)) {
            return 0;
        }
        var woodcutting = Config.get().woodcutting;
        int unlock = SkillTrees.WOODCUTTING.capstone(WoodcuttingNodes.HEARTWOOD.id()).map(found -> found.level()).orElse(250);
        double chance = LevelChance.between(trees.level(player, Skill.WOODCUTTING), unlock, MAX_LEVEL,
                woodcutting.heartwoodChanceStart, woodcutting.heartwoodChanceEnd);
        if (!procs.roll(player.getUUID(), KEY, chance)) {
            return 0;
        }
        actionBar.show(player, Component.translatable("skillcraft.woodcutting.heartwood").withStyle(ChatFormatting.GOLD));
        PlayerEffects.soundAround(player, SoundEvents.AMETHYST_BLOCK_CHIME, 1.0f, 0.9f);
        return 100;
    }
}
