package com.camperscrub.skillcraft.skill.mining;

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
 * Mining's level 250 capstone: each ore Ultimine breaks for you has a chance to drop double. The
 * chance starts at 10% at level 250 and climbs evenly to 25% at level 1000. It is +100 Yield on
 * that one break, rolled with the same counter as every other proc.
 */
public final class Motherlode implements YieldSource {

    public static double yieldAmount() {
        return 100;
    }

    private static final int MAX_LEVEL = 1000;
    private static final ProcKey KEY = new ProcKey("motherlode", "ore");

    private final TreeService trees;
    private final Ultimine ultimine;
    private final ProcRoller procs;
    private final ActionBar actionBar;

    public Motherlode(TreeService trees, Ultimine ultimine, ProcRoller procs, ActionBar actionBar) {
        this.trees = trees;
        this.ultimine = ultimine;
        this.procs = procs;
        this.actionBar = actionBar;
    }

    @Override
    public double yieldFor(ServerPlayer player, BlockState state) {
        if (!ultimine.isBreaking() || !state.is(MiningTags.MINING_YIELD)
                || !trees.hasCapstone(player, MiningNodes.MOTHERLODE)) {
            return 0;
        }
        var mining = Config.get().mining;
        int unlock = SkillTrees.MINING.capstone(MiningNodes.MOTHERLODE.id())
                .map(found -> found.level()).orElse(250);
        double chance = LevelChance.between(trees.level(player, Skill.MINING), unlock, MAX_LEVEL,
                mining.motherlodeChanceStart, mining.motherlodeChanceEnd);
        if (!procs.roll(player.getUUID(), KEY, chance)) {
            return 0;
        }
        actionBar.show(player, Component.translatable("skillcraft.mining.motherlode").withStyle(ChatFormatting.GOLD));
        PlayerEffects.soundAround(player, SoundEvents.AMETHYST_BLOCK_CHIME, 1.0f, 1.2f);
        return yieldAmount();
    }
}
