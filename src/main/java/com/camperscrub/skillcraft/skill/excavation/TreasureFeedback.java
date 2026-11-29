package com.camperscrub.skillcraft.skill.excavation;

import com.camperscrub.skillcraft.feedback.ActionBar;
import com.camperscrub.skillcraft.feedback.ParticleRing;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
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

/** What the player sees and hears when Treasure Hunter finds something. */
public final class TreasureFeedback {

    private final ActionBar actionBar;

    public TreasureFeedback(ActionBar actionBar) {
        this.actionBar = actionBar;
    }

    /**
     * Every find: a ring of sparkles and a bell note for its tier, heard by players nearby.
     * Rare and up also say what was found; Common and Uncommon are too frequent for that.
     */
    public void found(ServerLevel level, ServerPlayer player, BlockPos pos, TreasureTier tier, List<ItemStack> items) {
        Vec3 centre = Vec3.atCenterOf(pos);
        sparkle(level, centre, tier, 0.5);
        if (tier.ordinal() >= TreasureTier.RARE.ordinal()) {
            level.sendParticles(ParticleTypes.END_ROD, centre.x, centre.y, centre.z,
                    tier.ordinal() * 2, 0.3, 0.3, 0.3, 0.05);
            if (!items.isEmpty()) {
                actionBar.show(player, Component.translatable("skillcraft.treasure.found",
                        tierName(tier), items.get(0).getHoverName()).withColor(TreasureStyle.colour(tier)));
            }
        }
        bell(level, centre, tier);
    }

    /** A second find upgraded below Mythic: "✦ Refined! Rare → Epic", a double ring and a chime. */
    public void refined(ServerLevel level, ServerPlayer player, BlockPos pos, TreasureTier from, TreasureTier to) {
        actionBar.show(player, Component.translatable("skillcraft.treasure.refined", tierName(from), tierName(to))
                .withStyle(ChatFormatting.AQUA));
        Vec3 centre = Vec3.atCenterOf(pos);
        sparkle(level, centre, to, 0.5);
        sparkle(level, centre.add(0, 0.5, 0), to, 0.8);
        bell(level, centre, to);
        playSound(player, SoundEvents.AMETHYST_BLOCK_RESONATE, 1.2f);
    }

    /**
     * A Mythic find: a big title with the item's name, a sound nothing else in the mod uses and a
     * burst from the block. Only the finder gets the title; nothing goes to chat.
     */
    public void mythic(ServerLevel level, ServerPlayer player, BlockPos pos, List<ItemStack> items) {
        Component title = Component.translatable("skillcraft.treasure.mythic")
                .withStyle(ChatFormatting.BOLD)
                .withColor(TreasureStyle.colour(TreasureTier.MYTHIC));
        Component name = items.isEmpty() ? Component.empty()
                : items.get(0).getHoverName().copy().withStyle(ChatFormatting.GOLD);
        // Subtitle before title: the title packet is what makes both appear.
        player.connection.send(new ClientboundSetTitlesAnimationPacket(10, 70, 20));
        player.connection.send(new ClientboundSetSubtitleTextPacket(name));
        player.connection.send(new ClientboundSetTitleTextPacket(title));

        playSound(player, SoundEvents.END_PORTAL_SPAWN, 1.0f);
        Vec3 centre = Vec3.atCenterOf(pos);
        sparkle(level, centre, TreasureTier.MYTHIC, 0.8);
        level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, centre.x, centre.y, centre.z, 60, 0.4, 0.4, 0.4, 0.4);
    }

    /** "Rare", in the tier's colour. */
    private static Component tierName(TreasureTier tier) {
        return Component.translatable("skillcraft.treasure.tier." + tier.id()).withColor(TreasureStyle.colour(tier));
    }

    /** A flat ring of dust in the tier's colour around the hole, drifting up a little. */
    private static void sparkle(ServerLevel level, Vec3 centre, TreasureTier tier, double radius) {
        DustParticleOptions dust = new DustParticleOptions(TreasureStyle.colour(tier), 1.0f);
        for (ParticleRing.Offset offset : ParticleRing.points(TreasureStyle.sparkles(tier), radius)) {
            level.sendParticles(dust, centre.x + offset.x(), centre.y, centre.z + offset.z(), 1, 0, 0.05, 0, 0);
        }
    }

    /** The tier's bell note, from the hole. */
    private static void bell(ServerLevel level, Vec3 centre, TreasureTier tier) {
        level.playSound(null, centre.x, centre.y, centre.z, SoundEvents.NOTE_BLOCK_BELL, SoundSource.PLAYERS,
                0.8f, TreasureStyle.pitch(tier));
    }

    private static void playSound(ServerPlayer player, SoundEvent sound, float pitch) {
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                sound, SoundSource.PLAYERS, 0.75f, pitch);
    }
}
