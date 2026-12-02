package com.camperscrub.skillcraft.skill.excavation;

import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.tree.TreeService;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Excavation's Archaeologist node (an either/or with Gold Digger): brushing suspicious sand or
 * gravel rolls its archaeology loot table a second time, so it gives two items instead of one.
 * {@code BrushableBlockEntityMixin} calls in here; the tree service is set once at startup.
 */
public final class Archaeologist {

    private static TreeService trees;

    private Archaeologist() {
    }

    public static void install(TreeService treeService) {
        trees = treeService;
    }

    /**
     * The extra item for a block about to be unpacked, or empty if the brusher doesn't own the
     * node. Rolled with a fresh seed, so it isn't a copy of the block's own item.
     */
    public static ItemStack extraFind(ServerLevel level, LivingEntity brusher, ItemInstance brush,
                                      ResourceKey<LootTable> lootTable, BlockPos pos) {
        if (trees == null || !(brusher instanceof ServerPlayer player)
                || trees.rank(player, Skill.EXCAVATION, ExcavationNodes.ARCHAEOLOGIST) == 0) {
            return ItemStack.EMPTY;
        }
        LootTable table = level.getServer().reloadableRegistries().getLootTable(lootTable);
        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                .withLuck(player.getLuck())
                .withParameter(LootContextParams.THIS_ENTITY, player)
                .withParameter(LootContextParams.TOOL, brush)
                .create(LootContextParamSets.ARCHAEOLOGY);
        List<ItemStack> items = table.getRandomItems(params, level.getRandom().nextLong());
        return items.isEmpty() ? ItemStack.EMPTY : items.getFirst();
    }

    /** Pops the extra item out of the brushed face, like vanilla's own find. */
    public static void drop(ServerLevel level, BlockPos pos, Direction face, ItemStack stack) {
        Block.popResourceFromFace(level, pos, face == null ? Direction.UP : face, stack);
    }
}
