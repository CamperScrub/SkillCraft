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

    private SkillCraftParticles() {
    }

    public static void register() {
        Registry.register(BuiltInRegistries.PARTICLE_TYPE, SkillCraft.id("blood_drop"), BLOOD_DROP);
    }
}
