package com.camperscrub.skillcraft.particle;

import com.camperscrub.skillcraft.SkillCraft;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;

/** SkillCraft's own particles. The server sends them by type; the client decides how they look. */
public final class SkillCraftParticles {

    /** A drop of blood from a bleed tick: falls, then leaves a small splat where it lands. */
    public static final SimpleParticleType BLOOD_DROP = FabricParticleTypes.simple();

    /** A blood drop's gravity and friction. The server aims blood arcs with these, so they must match the particle. */
    public static final float BLOOD_DROP_GRAVITY = 0.75f;
    public static final float BLOOD_DROP_FRICTION = 0.98f;

    private SkillCraftParticles() {
    }

    public static void register() {
        Registry.register(BuiltInRegistries.PARTICLE_TYPE, SkillCraft.id("blood_drop"), BLOOD_DROP);
    }
}
