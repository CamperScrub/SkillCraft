package com.camperscrub.skillcraft.skill.mining;

import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.feedback.ActionBar;
import com.camperscrub.skillcraft.proc.ProcKey;
import com.camperscrub.skillcraft.proc.ProcRoller;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.tree.TreeService;
import com.camperscrub.skillcraft.yield.YieldSource;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Mining's level 500 capstone: a 5% chance that an ore drops triple. It's +200 Yield on that one
 * break, rolled with the same pseudo-random counter as every other proc, so streaks stay fair.
 * The drop handler asks once per break, so a jackpot's sound and message play exactly once.
 */
public final class Jackpot implements YieldSource {

    public static double chance() {
        return Config.get().mining.jackpotChance;
    }

    public static double yieldAmount() {
        return Config.get().mining.jackpotYield;
    }

    private static final ProcKey KEY = new ProcKey("jackpot", "ore");

    private final TreeService trees;
    private final ProcRoller procs;
    private final ActionBar actionBar;

    public Jackpot(TreeService trees, ProcRoller procs, ActionBar actionBar) {
        this.trees = trees;
        this.procs = procs;
        this.actionBar = actionBar;
    }

    @Override
    public double yieldFor(ServerPlayer player, BlockState state) {
        if (!state.is(MiningTags.MINING_YIELD) || !trees.hasCapstone(player, Skill.MINING, MiningNodes.JACKPOT)
                || !procs.roll(player.getUUID(), KEY, chance())) {
            return 0;
        }
        actionBar.show(player, Component.translatable("skillcraft.mining.jackpot").withStyle(ChatFormatting.GOLD));
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0f, 0.8f);
        return yieldAmount();
    }
}
