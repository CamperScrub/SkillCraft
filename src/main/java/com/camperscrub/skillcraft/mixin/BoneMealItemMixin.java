package com.camperscrub.skillcraft.mixin;

import com.camperscrub.skillcraft.skill.herbalism.ThriftyFertilizer;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(BoneMealItem.class)
public abstract class BoneMealItemMixin {

    /** Thrifty Fertilizer: if the bone meal was used up on a crop, maybe give it back. */
    @WrapMethod(method = "useOn")
    private InteractionResult skillcraft$thrifty(UseOnContext context, Operation<InteractionResult> original) {
        ItemStack stack = context.getItemInHand();
        int before = stack.getCount();
        InteractionResult result = original.call(context);
        if (stack.getCount() < before && context.getPlayer() instanceof ServerPlayer player
                && !context.getLevel().isClientSide()) {
            ThriftyFertilizer.refund(player, context.getLevel(), context.getClickedPos(), stack, before);
        }
        return result;
    }
}
