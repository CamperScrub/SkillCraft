package com.camperscrub.skillcraft.mixin;

import com.camperscrub.skillcraft.event.DamageAfterArmorCallback;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    /** Lets listeners add damage that armour doesn't reduce, such as Stab's bonus. */
    @ModifyReturnValue(method = "getDamageAfterArmorAbsorb", at = @At("RETURN"))
    private float skillcraft$afterArmor(float damage, @Local(argsOnly = true) DamageSource source) {
        return DamageAfterArmorCallback.EVENT.invoker().modify((LivingEntity) (Object) this, source, damage);
    }
}