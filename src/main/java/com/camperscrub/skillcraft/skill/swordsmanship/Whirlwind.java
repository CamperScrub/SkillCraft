package com.camperscrub.skillcraft.skill.swordsmanship;

import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.ability.AbilityTimings;
import com.camperscrub.skillcraft.feedback.ActionBar;
import com.camperscrub.skillcraft.perk.Cooldowns;
import com.camperscrub.skillcraft.perk.KeyActive;
import com.camperscrub.skillcraft.perk.KeyActiveInfo;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.tree.SkillTrees;
import com.camperscrub.skillcraft.tree.TreeService;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

import java.util.List;
import java.util.UUID;

/**
 * Swordsmanship's Whirlwind node (an either/or with Bloodrush). Press the active key (V) with a
 * sword to spin, hitting every hostile mob within 4 blocks with a full-strength sword hit (Sharpness
 * and the other damage enchantments apply) and starting a bleed on each. The hits are normal
 * sword hits, so Swordsmanship XP, Stab and the tree's damage nodes apply, and each costs 1 sword
 * durability. 60 seconds between spins; a spin with nothing in reach costs no cooldown.
 */
public final class Whirlwind implements KeyActive {

    public static double radius() {
        return Config.get().swordsmanship.whirlwindRadius;
    }

    public static long cooldownTicks() {
        return KeyActiveInfo.WHIRLWIND.cooldownTicks();
    }

    private final TreeService trees;
    private final RuptureHandler rupture;
    private final ActionBar actionBar;
    private final Cooldowns<UUID> cooldowns = new Cooldowns<>();

    public Whirlwind(TreeService trees, RuptureHandler rupture, ActionBar actionBar) {
        this.trees = trees;
        this.rupture = rupture;
        this.actionBar = actionBar;
    }

    @Override
    public KeyActiveInfo info() {
        return KeyActiveInfo.WHIRLWIND;
    }

    @Override
    public long cooldownTicksLeft(ServerPlayer player, long now) {
        return cooldowns.ticksLeft(player.getUUID(), now);
    }

    @Override
    public void restoreCooldown(ServerPlayer player, long now, long ticks) {
        cooldowns.start(player.getUUID(), now, ticks);
    }

    @Override
    public void forget(ServerPlayer player) {
        cooldowns.forget(player.getUUID());
    }

    @Override
    public boolean usableWith(ServerPlayer player, ItemStack held) {
        return held.is(ItemTags.SWORDS) && trees.rank(player, Skill.SWORDSMANSHIP, SwordsmanshipNodes.WHIRLWIND) > 0;
    }

    @Override
    public void use(ServerPlayer player) {
        long now = player.level().getServer().getTickCount();
        long left = cooldowns.ticksLeft(player.getUUID(), now);
        if (left > 0) {
            Component name = Component.translatable(SkillTrees.SWORDSMANSHIP.translationKey(SwordsmanshipNodes.WHIRLWIND));
            long seconds = Math.ceilDiv(left, AbilityTimings.TICKS_PER_SECOND);
            actionBar.show(player, Component.translatable("skillcraft.ability.cooldown", name,
                    AbilityTimings.minutesAndSeconds(seconds)).withStyle(ChatFormatting.RED));
            return;
        }
        ServerLevel level = player.level();
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(radius()),
                mob -> mob != player && mob instanceof Enemy && mob.isAlive()
                        && mob.distanceToSqr(player) <= radius() * radius());
        if (targets.isEmpty()) {
            actionBar.show(player, Component.translatable("skillcraft.active.no_target").withStyle(ChatFormatting.GRAY));
            return;
        }
        cooldowns.start(player.getUUID(), now, cooldownTicks());
        spinEffects(level, player);
        rupture.withGuaranteedRupture(() -> {
            for (LivingEntity target : targets) {
                ItemStack sword = player.getMainHandItem();
                if (!sword.is(ItemTags.SWORDS)) {
                    break; // the sword broke
                }
                hit(level, player, target, sword);
            }
        });
    }

    private static void hit(ServerLevel level, ServerPlayer player, LivingEntity target, ItemStack sword) {
        DamageSource source = level.damageSources().playerAttack(player);
        float base = (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE);
        float damage = EnchantmentHelper.modifyDamage(level, sword, target, source, base);
        if (target.hurtServer(level, source, damage)) {
            double dx = player.getX() - target.getX();
            double dz = player.getZ() - target.getZ();
            target.knockback(0.4, dx, dz, source, 0.4f);
            sword.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
        }
    }

    private static void spinEffects(ServerLevel level, ServerPlayer player) {
        double y = player.getY() + player.getBbHeight() * 0.5;
        for (int i = 0; i < 8; i++) {
            double angle = Math.PI * 2 * i / 8;
            level.sendParticles(ParticleTypes.SWEEP_ATTACK, player.getX() + Math.cos(angle) * 2, y,
                    player.getZ() + Math.sin(angle) * 2, 1, 0, 0, 0, 0);
        }
        level.playSound(null, player.getX(), y, player.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS,
                1.0f, 0.7f);
    }
}
