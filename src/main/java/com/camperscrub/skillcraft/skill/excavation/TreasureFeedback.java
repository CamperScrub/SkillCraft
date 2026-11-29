package com.camperscrub.skillcraft.skill.excavation;

import com.camperscrub.skillcraft.feedback.ActionBar;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** What the player sees and hears when Refined Finds upgrades a second item. */
public final class TreasureFeedback {

    private final ActionBar actionBar;

    public TreasureFeedback(ActionBar actionBar) {
        this.actionBar = actionBar;
    }

    /** An upgrade below Mythic: "✦ Refined!" and a chime. */
    public void refined(ServerPlayer player) {
        actionBar.show(player, Component.translatable("skillcraft.treasure.refined").withStyle(ChatFormatting.AQUA));
        playSound(player, SoundEvents.AMETHYST_BLOCK_RESONATE, 1.2f);
    }

    /**
     * A Mythic find: a big title with the item's name, a sound nothing else in the mod uses and a
     * burst from the block. Only the finder gets the title; nothing goes to chat.
     */
    public void mythic(ServerLevel level, ServerPlayer player, BlockPos pos, List<ItemStack> items) {
        Component title = Component.translatable("skillcraft.treasure.mythic")
                .withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD);
        Component name = items.isEmpty() ? Component.empty()
                : items.get(0).getHoverName().copy().withStyle(ChatFormatting.GOLD);
        // Subtitle before title: the title packet is what makes both appear.
        player.connection.send(new ClientboundSetTitlesAnimationPacket(10, 70, 20));
        player.connection.send(new ClientboundSetSubtitleTextPacket(name));
        player.connection.send(new ClientboundSetTitleTextPacket(title));

        playSound(player, SoundEvents.END_PORTAL_SPAWN, 1.0f);
        Vec3 centre = Vec3.atCenterOf(pos);
        level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, centre.x, centre.y, centre.z, 60, 0.4, 0.4, 0.4, 0.4);
    }

    private static void playSound(ServerPlayer player, SoundEvent sound, float pitch) {
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                sound, SoundSource.PLAYERS, 0.75f, pitch);
    }
}