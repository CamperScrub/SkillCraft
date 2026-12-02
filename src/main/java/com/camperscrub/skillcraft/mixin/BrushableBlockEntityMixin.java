package com.camperscrub.skillcraft.mixin;

import com.camperscrub.skillcraft.skill.excavation.Archaeologist;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Archaeologist: a second roll of the block's loot when it's unpacked, dropped with the first item. */
@Mixin(BrushableBlockEntity.class)
public abstract class BrushableBlockEntityMixin {

    @Shadow
    private ResourceKey<LootTable> lootTable;

    @Shadow
    private Direction hitDirection;

    @Unique
    private ItemStack skillcraft$extra = ItemStack.EMPTY;

    @Inject(method = "unpackLootTable", at = @At("HEAD"))
    private void skillcraft$rollAgain(ServerLevel level, LivingEntity brusher, ItemInstance brush, CallbackInfo ci) {
        if (lootTable != null) {
            skillcraft$extra = Archaeologist.extraFind(level, brusher, brush, lootTable,
                    ((BlockEntity) (Object) this).getBlockPos());
        }
    }

    @Inject(method = "dropContent", at = @At("TAIL"))
    private void skillcraft$dropExtra(ServerLevel level, LivingEntity brusher, ItemStack brush, CallbackInfo ci) {
        if (!skillcraft$extra.isEmpty()) {
            Archaeologist.drop(level, ((BlockEntity) (Object) this).getBlockPos(), hitDirection, skillcraft$extra);
            skillcraft$extra = ItemStack.EMPTY;
        }
    }
}
