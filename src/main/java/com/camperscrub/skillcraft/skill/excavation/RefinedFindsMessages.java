package com.camperscrub.skillcraft.skill.excavation;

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

/**
 * "✦ Refined Finds unlocked!" at level 400, then
 * "✦ Refined Finds improved: 50% second find, 25% upgrade" at each step.
 */
public final class RefinedFindsMessages implements XpListener {

    private static final DecimalFormat PERCENT = new DecimalFormat("0.#", DecimalFormatSymbols.getInstance(Locale.ROOT));

    private final ActionBar actionBar;

    public RefinedFindsMessages(ActionBar actionBar) {
        this.actionBar = actionBar;
    }

    @Override
    public void onXpAwarded(Player player, XpAward award) {
        if (award.skill() != Skill.EXCAVATION) {
            return;
        }
        if (RefinedFinds.unlockedBetween(award.oldLevel(), award.newLevel())) {
            actionBar.show(player, Component.translatable("skillcraft.unlock.refined_finds")
                    .withStyle(ChatFormatting.GOLD));
        } else if (RefinedFinds.improvedBetween(award.oldLevel(), award.newLevel())) {
            actionBar.show(player, Component.translatable("skillcraft.improved.refined_finds",
                            percent(RefinedFinds.secondFindChance(award.newLevel())),
                            percent(RefinedFinds.upgradeChance(award.newLevel())))
                    .withStyle(ChatFormatting.GOLD));
        }
    }

    private static String percent(double chance) {
        return PERCENT.format(chance * 100) + "%";
    }
}