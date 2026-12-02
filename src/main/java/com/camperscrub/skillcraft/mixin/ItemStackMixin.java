package com.camperscrub.skillcraft.mixin;

import com.camperscrub.skillcraft.perk.DurabilitySavers;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {

    /**
     * Applies durability savers (Hardened Picks and friends) before vanilla's own Unbreaking check.
     * Every other {@code hurtAndBreak} ends up here, and only player-held tools are affected.
     */
    @ModifyVariable(method = "hurtAndBreak(ILnet/minecraft/server/level/ServerLevel;Lnet/minecraft/server/level/ServerPlayer;Ljava/util/function/Consumer;)V",
            at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private int skillcraft$saveDurability(int amount, @Local(argsOnly = true) ServerPlayer player) {
        if (player == null || amount <= 0) {
            return amount;
        }
        double chance = DurabilitySavers.saveChance(player, (ItemStack) (Object) this);
        return DurabilitySavers.reduce(amount, chance, player.getRandom()::nextDouble);
    }
}
