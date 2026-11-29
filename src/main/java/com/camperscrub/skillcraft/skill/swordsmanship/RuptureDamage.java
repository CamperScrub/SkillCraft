package com.camperscrub.skillcraft.skill.swordsmanship;

import com.camperscrub.skillcraft.SkillCraft;
import com.camperscrub.skillcraft.mixin.LivingEntityAccessor;
import com.camperscrub.skillcraft.particle.SkillCraftParticles;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;

import java.util.Optional;

/** Deals bleed damage with Rupture's own damage type, without changing how sword hits land. */
public final class RuptureDamage {

    /** {@code data/skillcraft/damage_type/rupture.json}. */
    public static final ResourceKey<DamageType> RUPTURE = ResourceKey.create(Registries.DAMAGE_TYPE, SkillCraft.id("rupture"));

    private RuptureDamage() {
    }

    /**
     * One bleed tick. The owner is the damage's cause, so a bleed kill counts as theirs (drops,
     * vanilla XP, kill bonus). There's no direct entity, so it never counts as a sword hit.
     */
    public static void deal(LivingEntity target, ServerPlayer owner, float amount) {
        if (!(target.level() instanceof ServerLevel level)) {
            return;
        }
        DamageSource source = level.damageSources().source(RUPTURE, null, owner);

        // Bypassing the cooldown still starts a new one; put the old one back so the next sword
        // hit lands exactly as it would have.
        LivingEntityAccessor saved = (LivingEntityAccessor) target;
        int cooldown = target.damageCooldownTime;
        float lastHurt = saved.skillcraft$getLastHurt();
        target.hurtServer(level, source, amount);
        target.damageCooldownTime = cooldown;
        saved.skillcraft$setLastHurt(lastHurt);

        // A few drops from around the wound, flung out a little; gravity does the rest on the client
        level.sendParticles(SkillCraftParticles.BLOOD_DROP, target.getX(), target.getY() + target.getBbHeight() * 0.6,
                target.getZ(), 3, 0.2, 0.15, 0.2, 0.03);
    }

    /** The player whose bleed dealt this damage, if it was a bleed tick. */
    public static Optional<ServerPlayer> owner(DamageSource source) {
        return source.is(RUPTURE) && source.getEntity() instanceof ServerPlayer player
                ? Optional.of(player) : Optional.empty();
    }
}