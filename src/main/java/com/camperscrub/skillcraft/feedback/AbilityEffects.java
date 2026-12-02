package com.camperscrub.skillcraft.feedback;

import com.camperscrub.skillcraft.ability.AbilityFeedback;
import com.camperscrub.skillcraft.ability.AbilityTimings;
import com.camperscrub.skillcraft.ability.SuperAbility;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

/**
 * Ability messages, sounds and particles. Activation is the big moment and is heard by players
 * nearby; every other cue is sent to the player alone.
 */
public final class AbilityEffects implements AbilityFeedback {

    @Override
    public void locked(ServerPlayer player, SuperAbility ability) {
        message(player, Component.translatable("skillcraft.ability.locked", ability.name(),
                AbilityTimings.UNLOCK_LEVEL), ChatFormatting.GRAY);
    }

    @Override
    public void readied(ServerPlayer player, SuperAbility ability) {
        message(player, Component.translatable("skillcraft.ability.readied", ability.name()), ChatFormatting.GREEN);
        playToPlayer(player, SoundEvents.ARMOR_EQUIP_IRON, 0.8f, 1.3f);
        playToPlayer(player, holder(SoundEvents.ENCHANTMENT_TABLE_USE), 0.5f, 1.4f);
        if (player.level() instanceof ServerLevel level) {
            gatherIntoTool(level, player);
            spiral(level, player, ability);
        }
    }

    @Override
    public void lowered(ServerPlayer player, SuperAbility ability) {
        message(player, Component.translatable("skillcraft.ability.lowered", ability.name()), ChatFormatting.GRAY);
        playToPlayer(player, SoundEvents.UI_BUTTON_CLICK, 0.4f, 0.7f);
    }

    @Override
    public void onCooldown(ServerPlayer player, SuperAbility ability, long secondsLeft) {
        message(player, Component.translatable("skillcraft.ability.cooldown", ability.name(),
                AbilityTimings.minutesAndSeconds(secondsLeft)), ChatFormatting.RED);
    }

    @Override
    public void activated(ServerPlayer player, SuperAbility ability) {
        player.sendOverlayMessage(Component.translatable("skillcraft.ability.activated", ability.name())
                .withColor(SkillPalette.of(ability.skill()).light()));
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1.0f, 1.4f);
        ring(player, ability, 24, 1.0, 1.0, 1.2f);
        if (player.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.2, player.getZ(),
                    6, 0.4, 0.4, 0.4, 0.05);
        }
    }

    @Override
    public void woreOff(ServerPlayer player, SuperAbility ability) {
        message(player, Component.translatable("skillcraft.ability.wore_off", ability.name()), ChatFormatting.GRAY);
        playToPlayer(player, holder(SoundEvents.BEACON_DEACTIVATE), 0.6f, 1.5f);
        if (player.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.WHITE_SMOKE, player.getX(), player.getY() + 1, player.getZ(),
                    8, 0.3, 0.4, 0.3, 0.01);
        }
    }

    @Override
    public void refreshed(ServerPlayer player, SuperAbility ability) {
        message(player, Component.translatable("skillcraft.ability.refreshed", ability.name()), ChatFormatting.GREEN);
        playToPlayer(player, SoundEvents.NOTE_BLOCK_CHIME, 0.7f, 1.6f);
    }

    private static void message(ServerPlayer player, Component text, ChatFormatting colour) {
        player.sendOverlayMessage(text.copy().withStyle(colour));
    }

    /** A sound only this player hears, at their position. */
    private static void playToPlayer(ServerPlayer player, Holder<SoundEvent> sound, float volume, float pitch) {
        player.connection.send(new ClientboundSoundPacket(sound, SoundSource.PLAYERS,
                player.getX(), player.getY(), player.getZ(), volume, pitch, player.getRandom().nextLong()));
    }

    /** Most sounds are plain {@code SoundEvent}s; the sound packet wants a registry {@code Holder}. */
    private static Holder<SoundEvent> holder(SoundEvent sound) {
        return BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound);
    }

    /** A flat ring of dust in the skill's colour around the player, {@code height} above their feet. */
    private static void ring(ServerPlayer player, SuperAbility ability, int count, double radius, double height, float size) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        DustParticleOptions dust = new DustParticleOptions(SkillPalette.of(ability.skill()).fill(), size);
        for (ParticleRing.Offset offset : ParticleRing.points(count, radius)) {
            level.sendParticles(dust, player.getX() + offset.x(), player.getY() + height, player.getZ() + offset.z(),
                    1, 0, 0, 0, 0);
        }
    }

    /** Enchanting glyphs from all around, flying into the held tool. */
    private static void gatherIntoTool(ServerLevel level, ServerPlayer player) {
        Vec3 tool = player.getEyePosition().add(player.getLookAngle().scale(0.5)).subtract(0, 0.5, 0);
        RandomSource random = player.getRandom();
        for (int glyph = 0; glyph < 16; glyph++) {
            // A random direction, 1.5 blocks out. A glyph starts at its spawn point plus its
            // "speed" and flies into the spawn point, so spawning at the tool brings it in.
            Vec3 from = new Vec3(random.nextGaussian(), random.nextGaussian(), random.nextGaussian())
                    .normalize().scale(1.5);
            level.sendParticles(ParticleTypes.ENCHANT, tool.x, tool.y, tool.z, 0, from.x, from.y, from.z, 1.0);
        }
    }

    /** Swirls in the skill's colour, winding twice round the player from feet to head. */
    private static void spiral(ServerLevel level, ServerPlayer player, SuperAbility ability) {
        ColorParticleOption swirl = ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT,
                0xFF000000 | SkillPalette.of(ability.skill()).fill());
        for (ParticleRing.Point point : ParticleRing.helix(24, 0.7, 2.0, 2)) {
            level.sendParticles(swirl, player.getX() + point.x(), player.getY() + point.y(),
                    player.getZ() + point.z(), 1, 0, 0, 0, 0);
        }
    }
}
