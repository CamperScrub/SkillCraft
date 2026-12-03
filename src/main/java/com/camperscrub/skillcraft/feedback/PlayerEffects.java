package com.camperscrub.skillcraft.feedback;

import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;

/** Small sound and title helpers that several kinds of feedback share. */
public final class PlayerEffects {

    /** Ticks a title takes to fade in and out. */
    private static final int TITLE_FADE_IN = 10;
    private static final int TITLE_FADE_OUT = 20;

    private PlayerEffects() {
    }

    /** A sound from the player's position that players nearby hear too. */
    public static void soundAround(Player player, SoundEvent sound, float volume, float pitch) {
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS,
                volume, pitch);
    }

    /** {@link #soundAround(Player, SoundEvent, float, float)} for sounds that are registry holders. */
    public static void soundAround(Player player, Holder<SoundEvent> sound, float volume, float pitch) {
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS,
                volume, pitch);
    }

    /** A big on-screen title with a line under it, shown to this player only for {@code stayTicks}. */
    public static void title(ServerPlayer player, Component title, Component subtitle, int stayTicks) {
        // Subtitle before title: the title packet is what makes both appear.
        player.connection.send(new ClientboundSetTitlesAnimationPacket(TITLE_FADE_IN, stayTicks, TITLE_FADE_OUT));
        player.connection.send(new ClientboundSetSubtitleTextPacket(subtitle));
        player.connection.send(new ClientboundSetTitleTextPacket(title));
    }
}
