package com.camperscrub.skillcraft.skill.woodcutting;

import com.camperscrub.skillcraft.feedback.ActionBar;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.xp.XpAward;
import com.camperscrub.skillcraft.xp.XpListener;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

/** "✦ Sweep unlocked!" at level 400, then "✦ Sweep improved: 20 logs" at each step. */
public final class SweepMessages implements XpListener {

    private final ActionBar actionBar;

    public SweepMessages(ActionBar actionBar) {
        this.actionBar = actionBar;
    }

    @Override
    public void onXpAwarded(Player player, XpAward award) {
        if (award.skill() != Skill.WOODCUTTING) {
            return;
        }
        if (Sweep.unlockedBetween(award.oldLevel(), award.newLevel())) {
            actionBar.show(player, Component.translatable("skillcraft.unlock.sweep").withStyle(ChatFormatting.GOLD));
        } else if (Sweep.improvedBetween(award.oldLevel(), award.newLevel())) {
            actionBar.show(player, Component.translatable("skillcraft.improved.sweep", Sweep.logsAtLevel(award.newLevel()))
                    .withStyle(ChatFormatting.GOLD));
        }
    }
}