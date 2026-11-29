package com.camperscrub.skillcraft.feedback;

import com.camperscrub.skillcraft.xp.XpAward;
import com.camperscrub.skillcraft.xp.XpListener;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

import java.util.List;

/** Unlock and "improved" action bar messages for every stepped passive. */
public final class PassiveMessages implements XpListener {

    private final List<SteppedPassive> passives;
    private final ActionBar actionBar;

    public PassiveMessages(List<SteppedPassive> passives, ActionBar actionBar) {
        this.passives = List.copyOf(passives);
        this.actionBar = actionBar;
    }

    @Override
    public void onXpAwarded(Player player, XpAward award) {
        for (SteppedPassive passive : passives) {
            if (passive.skill() != award.skill()) {
                continue;
            }
            passive.messageFor(award.oldLevel(), award.newLevel()).ifPresent(message ->
                    actionBar.show(player, Component.translatable(message.key(), message.args().toArray())
                            .withStyle(ChatFormatting.GOLD)));
        }
    }
}
