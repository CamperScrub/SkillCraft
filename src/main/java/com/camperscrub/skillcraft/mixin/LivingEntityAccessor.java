package com.camperscrub.skillcraft.mixin;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Reads and writes {@code LivingEntity.lastHurt}, which is protected, for Rupture's damage. */
@Mixin(LivingEntity.class)
public interface LivingEntityAccessor {

    @Accessor("lastHurt")
    float skillcraft$getLastHurt();

    @Accessor("lastHurt")
    void skillcraft$setLastHurt(float value);
}