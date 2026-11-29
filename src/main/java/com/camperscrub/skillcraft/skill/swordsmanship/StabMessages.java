package com.camperscrub.skillcraft.skill.swordsmanship;

import com.camperscrub.skillcraft.feedback.ActionBar;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.xp.XpAward;
import com.camperscrub.skillcraft.xp.XpListener;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/** "✦ Stab unlocked!" at level 400, then "✦ Stab improved: +1.5" at each step. */
public final class StabMessages implements XpListener {

    private static final DecimalFormat DAMAGE = new DecimalFormat("0.#", DecimalFormatSymbols.getInstance(Locale.ROOT));

    private final ActionBar actionBar;

    public StabMessages(ActionBar actionBar) {
        this.actionBar = actionBar;
    }

    @Override
    public void onXpAwarded(Player player, XpAward award) {
        if (award.skill() != Skill.SWORDSMANSHIP) {
            return;
        }
        if (Stab.unlockedBetween(award.oldLevel(), award.newLevel())) {
            actionBar.show(player, Component.translatable("skillcraft.unlock.stab").withStyle(ChatFormatting.GOLD));
        } else if (Stab.improvedBetween(award.oldLevel(), award.newLevel())) {
            actionBar.show(player, Component.translatable("skillcraft.improved.stab",
                    DAMAGE.format(Stab.bonusDamage(award.newLevel()))).withStyle(ChatFormatting.GOLD));
        }
    }
}