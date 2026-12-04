package com.camperscrub.skillcraft.mixin;

import com.camperscrub.skillcraft.skill.herbalism.LightStep;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FarmlandBlock.class)
public abstract class FarmlandBlockMixin {

    /** Light Step: farmland a protected player lands on stays farmland. */
    @Inject(method = "turnToBaseBlock", at = @At("HEAD"), cancellable = true)
    private void skillcraft$lightStep(Entity entity, BlockState state, Level level, BlockPos pos, CallbackInfo ci) {
        if (entity != null && LightStep.protects(entity)) {
            ci.cancel();
        }
    }
}
