package com.camperscrub.skillcraft.mixin;

import com.camperscrub.skillcraft.perk.BlockXpBoosts;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Block.class)
public abstract class BlockMixin {

    /** Boosts the experience a block drops (Spelunker) when a player is breaking it. */
    @ModifyVariable(method = "popExperience", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private int skillcraft$boostExperience(int amount, @Local(argsOnly = true) ServerLevel level) {
        return BlockXpBoosts.apply(amount, level.getRandom()::nextDouble);
    }
}
