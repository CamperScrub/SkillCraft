package com.camperscrub.skillcraft.feedback;

import com.camperscrub.skillcraft.config.SkillCraftConfig;
import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.tree.SkillPointRules;
import com.camperscrub.skillcraft.xp.XpAward;
import com.camperscrub.skillcraft.xp.XpListener;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;

import java.util.OptionalInt;

/**
 * The server's part of a level-up: a sound, and at milestones a big on-screen title, fireworks and
 * an announcement. The client shows the level-up toast itself ({@code LevelUpToasts}).
 */
public final class LevelUpFeedback implements XpListener {

    private final SkillPointRules pointRules;
    private final MilestoneFireworks fireworks;
    private final int maxLevel;

    public LevelUpFeedback(SkillPointRules pointRules, MilestoneFireworks fireworks, int maxLevel) {
        this.pointRules = pointRules;
        this.fireworks = fireworks;
        this.maxLevel = maxLevel;
    }

    @Override
    public void onXpAwarded(Player player, XpAward award) {
        if (!award.leveledUp()) {
            return;
        }
        OptionalInt milestone = pointRules.milestoneCrossed(award.oldLevel(), award.newLevel());
        if (milestone.isPresent()) {
            celebrateMilestone(player, award, milestone.getAsInt());
        } else {
            playSound(player, SoundEvents.PLAYER_LEVELUP);
        }
    }

    private void celebrateMilestone(Player player, XpAward award, int milestone) {
        boolean mastery = milestone == maxLevel;
        playSound(player, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE);
        if (player instanceof ServerPlayer serverPlayer) {
            showTitle(serverPlayer, award.skill(), milestone, mastery);
        }
        SkillCraftConfig.General general = Config.get().general;
        if (general.milestoneFireworks) {
            fireworks.launch(player, award.skill(), milestone);
        }

        MinecraftServer server = player.level().getServer();
        if (server == null || !(mastery ? general.masteryAnnouncements : general.milestoneAnnouncements)) {
            return;
        }
        Component name = player.getDisplayName().copy().withStyle(ChatFormatting.WHITE, ChatFormatting.BOLD);
        Component level = Component.literal(String.valueOf(milestone)).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD);
        Component skill = SkillStyle.name(award.skill());

        if (mastery) {
            Component banner = Component.translatable("skillcraft.mastery.banner")
                    .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD);
            server.getPlayerList().broadcastSystemMessage(banner, false);
            server.getPlayerList().broadcastSystemMessage(Component.translatable("skillcraft.mastery.announce",
                    name, skill, level).withStyle(ChatFormatting.YELLOW), false);
            server.getPlayerList().broadcastSystemMessage(banner, false);
        } else {
            server.getPlayerList().broadcastSystemMessage(Component.translatable("skillcraft.milestone.announce",
                    name, level, skill).withStyle(ChatFormatting.GOLD), false);
        }
    }

    /** "Mining 500" across the screen in the skill's colour, with "Milestone reached" (or "★ Mastered ★") under it. */
    private static void showTitle(ServerPlayer player, Skill skill, int level, boolean mastery) {
        Component title = Component.translatable("skillcraft.milestone.title",
                        Component.translatable(skill.translationKey()), level)
                .withStyle(ChatFormatting.BOLD)
                .withColor(SkillPalette.of(skill).light());
        Component subtitle = mastery
                ? Component.translatable("skillcraft.mastery.subtitle").withStyle(ChatFormatting.GOLD)
                : Component.translatable("skillcraft.milestone.subtitle").withStyle(ChatFormatting.GRAY);
        // Subtitle before title: the title packet is what makes both appear.
        player.connection.send(new ClientboundSetTitlesAnimationPacket(10, 50, 20));
        player.connection.send(new ClientboundSetSubtitleTextPacket(subtitle));
        player.connection.send(new ClientboundSetTitleTextPacket(title));
    }

    private static void playSound(Player player, SoundEvent sound) {
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                sound, SoundSource.PLAYERS, 0.75f, 1.0f);
    }
}
