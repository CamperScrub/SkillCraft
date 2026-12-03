package com.camperscrub.skillcraft.mixin;

import com.camperscrub.skillcraft.perk.BlockXpBoosts;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(ServerPlayerGameMode.class)
public abstract class ServerPlayerGameModeMixin {

    @Shadow
    protected ServerLevel level;

    @Shadow
    @Final
    protected ServerPlayer player;

    /**
     * Remembers who is breaking which block while it breaks, so {@code BlockMixin} can boost the
     * orbs it drops. The finally block forgets it again even if breaking throws, so a failed
     * break can't leave a stale entry for the next block to read.
     */
    @WrapMethod(method = "destroyBlock")
    private boolean skillcraft$trackBreaking(BlockPos pos, Operation<Boolean> original) {
        BlockXpBoosts.startBreaking(player, level.getBlockState(pos));
        try {
            return original.call(pos);
        } finally {
            BlockXpBoosts.finishBreaking();
        }
    }
}
