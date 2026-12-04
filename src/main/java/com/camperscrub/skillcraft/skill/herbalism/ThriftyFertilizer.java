package com.camperscrub.skillcraft.skill.herbalism;

import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.tree.TreeService;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Thrifty Fertilizer: bone meal used on a crop has a 50% chance not to be used up. The bone meal
 * mixin calls {@link #refund} after each use; it gives the item back by restoring the stack.
 */
public final class ThriftyFertilizer {

    private static volatile TreeService trees;

    private ThriftyFertilizer() {
    }

    public static void install(TreeService service) {
        trees = service;
    }

    /**
     * Called after {@code player} used bone meal at {@code pos} and {@code stack} shrank from
     * {@code countBefore}. Puts the bone meal back with the configured chance if the target was a crop.
     */
    public static void refund(ServerPlayer player, Level level, BlockPos pos, ItemStack stack, int countBefore) {
        TreeService service = trees;
        if (service == null || service.rank(player, HerbalismNodes.THRIFTY_FERTILIZER) == 0
                || !level.getBlockState(pos).is(HerbalismTags.CROPS)
                || player.getRandom().nextDouble() >= Config.get().herbalism.thriftyFertilizerChance) {
            return;
        }
        stack.setCount(countBefore);
    }
}
