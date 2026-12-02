package com.camperscrub.skillcraft.mixin;

import com.camperscrub.skillcraft.ability.BreakSpeedBoosts;
import com.camperscrub.skillcraft.skill.swordsmanship.CritPerks;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(Player.class)
public abstract class PlayerMixin {

    /** Applies ability speed boosts. Runs on both sides, so the client and server agree on break times. */
    @ModifyReturnValue(method = "getDestroySpeed", at = @At("RETURN"))
    private float skillcraft$boostDestroySpeed(float speed, @Local(argsOnly = true) BlockState state) {
        return speed * BreakSpeedBoosts.multiplier((Player) (Object) this, state);
    }

    /** Blade Dancer: every third sword hit in a row on one target is a crit. */
    @ModifyExpressionValue(method = "attack", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Player;canCriticalAttack(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean skillcraft$bladeDancer(boolean critical, @Local(argsOnly = true) Entity target) {
        return CritPerks.critical((Player) (Object) this, target, critical);
    }

    /** Keen Edge and Blade Dancer: the crit multiplier, 1.5× in vanilla. */
    @ModifyConstant(method = "attack", constant = @Constant(floatValue = 1.5f))
    private float skillcraft$critMultiplier(float multiplier) {
        return CritPerks.multiplier((Player) (Object) this, multiplier);
    }
}
