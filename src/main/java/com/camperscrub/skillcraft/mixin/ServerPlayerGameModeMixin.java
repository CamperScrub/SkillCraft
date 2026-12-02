package com.camperscrub.skillcraft.mixin;

import com.camperscrub.skillcraft.perk.BlockXpBoosts;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayerGameMode.class)
public abstract class ServerPlayerGameModeMixin {

    @Shadow
    protected ServerLevel level;

    @Shadow
    @Final
    protected ServerPlayer player;

    /** Remembers who is breaking which block, so {@code BlockMixin} can boost the orbs it drops. */
    @Inject(method = "destroyBlock", at = @At("HEAD"))
    private void skillcraft$startBreaking(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        BlockXpBoosts.startBreaking(player, level.getBlockState(pos));
    }

    @Inject(method = "destroyBlock", at = @At("RETURN"))
    private void skillcraft$finishBreaking(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        BlockXpBoosts.finishBreaking();
    }
}
