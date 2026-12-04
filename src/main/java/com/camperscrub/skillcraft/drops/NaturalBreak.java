package com.camperscrub.skillcraft.drops;

import com.camperscrub.skillcraft.data.PlacedBlockTracker;
import com.camperscrub.skillcraft.skill.herbalism.Crops;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;

/**
 * A natural block broken by a player, worked out from a loot roll. Every passive that changes
 * block drops starts with {@link #from}, so the rules for "does this count" live in one place.
 */
public record NaturalBreak(ServerPlayer player, BlockState state, BlockPos pos) {

    /** Changes the drops of a natural block a player broke, after its loot table rolled. */
    @FunctionalInterface
    public interface DropsListener {

        /** {@code drops} is never empty and can be changed in place. */
        void onDrops(NaturalBreak broken, LootContext context, List<ItemStack> drops);
    }

    /**
     * Calls {@code listener} for every natural block a player breaks that dropped something
     * (Fortune and Silk Touch already applied). Listeners run in the order they're registered,
     * which matters: Smelter's Touch must cook before Yield copies the drops.
     */
    public static void listen(PlacedBlockTracker placedBlocks, DropsListener listener) {
        LootTableEvents.MODIFY_DROPS.register((table, context, drops) -> {
            if (!drops.isEmpty()) {
                from(table, context, placedBlocks).ifPresent(broken -> listener.onDrops(broken, context, drops));
            }
        });
    }

    /**
     * The break behind this loot roll, or empty if it doesn't count: not a block's drops, not
     * broken by a player in survival, a table the block pulls in rather than its own, or a block
     * a player placed.
     */
    public static Optional<NaturalBreak> from(Holder<LootTable> table, LootContext context,
                                              PlacedBlockTracker placedBlocks) {
        BlockState state = context.getOptional(LootContextParams.BLOCK_STATE);
        Vec3 origin = context.getOptional(LootContextParams.ORIGIN);
        if (state == null || origin == null
                || !(context.getOptional(LootContextParams.THIS_ENTITY) instanceof ServerPlayer player)
                || player.isCreative()) {
            return Optional.empty();
        }
        // Only the block's own table, not one it pulls in (or one of ours), so nothing runs twice.
        Optional<ResourceKey<LootTable>> blockTable = state.getBlock().getLootTable();
        if (blockTable.isEmpty() || !table.is(blockTable.get())) {
            return Optional.empty();
        }
        BlockPos pos = BlockPos.containing(origin);
        if (!Crops.ignoresPlacedRule(state) && placedBlocks.isPlaced(context.getLevel(), pos)) {
            return Optional.empty();
        }
        return Optional.of(new NaturalBreak(player, state, pos));
    }
}