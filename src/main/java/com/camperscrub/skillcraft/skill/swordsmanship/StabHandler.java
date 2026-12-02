package com.camperscrub.skillcraft.skill.swordsmanship;

import com.camperscrub.skillcraft.event.DamageAfterArmorCallback;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.xp.SkillLevels;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * Swordsmanship's level 400 passive: adds Stab's bonus to sword hits after armour, so only the
 * bonus pierces armour. It's part of the same hit, not a second one, so the damage cooldown
 * can't swallow it.
 */
public final class StabHandler {

    private final SkillLevels levels;

    public StabHandler(SkillLevels levels) {
        this.levels = levels;
    }

    public void register() {
        DamageAfterArmorCallback.EVENT.register(this::addBonus);
    }

    private float addBonus(LivingEntity target, DamageSource source, float damage) {
        return SwordAttack.attacker(source).map(player -> {
            int level = levels.level(player, Skill.SWORDSMANSHIP);
            double bonus = target instanceof Player ? Stab.bonusAgainstPlayers(level) : Stab.bonusDamage(level);
            if (bonus > 0 && target.getArmorValue() > 0) {
                pierce(target);
            }
            return damage + (float) bonus;
        }).orElse(damage);
    }

    /** Against armour, a metallic hit and a few sparks show the bonus going through it. */
    private static void pierce(LivingEntity target) {
        if (!(target.level() instanceof ServerLevel level)) {
            return;
        }
        double y = target.getY() + target.getBbHeight() * 0.6;
        level.sendParticles(ParticleTypes.ENCHANTED_HIT, target.getX(), y, target.getZ(), 6, 0.2, 0.2, 0.2, 0.1);
        level.playSound(null, target.getX(), y, target.getZ(), SoundEvents.TRIDENT_HIT, SoundSource.PLAYERS, 0.5f, 1.4f);
    }
}