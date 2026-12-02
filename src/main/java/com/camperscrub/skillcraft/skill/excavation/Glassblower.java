package com.camperscrub.skillcraft.skill.excavation;

import com.camperscrub.skillcraft.data.PlacedBlockTracker;
import com.camperscrub.skillcraft.drops.NaturalBreak;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.tree.TreeService;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Excavation's Glassblower node, which the player can switch off and on: natural sand and red sand
 * drop what smelting them gives (glass) instead. The result comes from the furnace recipes, so a
 * datapack or mod that changes them is followed.
 *
 * <p>Register this before {@code YieldDropHandler}, so Yield copies the glass.
 */
public final class Glassblower {

    private final TreeService trees;
    private final PlacedBlockTracker placedBlocks;
    /** Item → what smelting it gives, or empty. Cleared when datapacks reload. */
    private final Map<Item, Optional<ItemStack>> smelted = new HashMap<>();

    public Glassblower(TreeService trees, PlacedBlockTracker placedBlocks) {
        this.trees = trees;
        this.placedBlocks = placedBlocks;
    }

    public void register() {
        LootTableEvents.MODIFY_DROPS.register(this::onDrops);
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resources, success) -> smelted.clear());
    }

    private void onDrops(Holder<LootTable> table, LootContext context, List<ItemStack> drops) {
        if (drops.isEmpty()) {
            return;
        }
        Optional<NaturalBreak> found = NaturalBreak.from(table, context, placedBlocks);
        if (found.isEmpty() || !found.get().state().is(BlockTags.SAND)
                || !trees.isOn(found.get().player(), Skill.EXCAVATION, ExcavationNodes.GLASSBLOWER)) {
            return;
        }
        ServerLevel level = context.getLevel();
        for (int i = 0; i < drops.size(); i++) {
            ItemStack drop = drops.get(i);
            Optional<ItemStack> result = smeltedFor(level, drop.getItem());
            if (result.isPresent()) {
                drops.set(i, result.get().copyWithCount(result.get().getCount() * drop.getCount()));
            }
        }
    }

    private Optional<ItemStack> smeltedFor(ServerLevel level, Item item) {
        return smelted.computeIfAbsent(item, key -> {
            SingleRecipeInput input = new SingleRecipeInput(new ItemStack(key));
            return level.getServer().getRecipeManager().getRecipeFor(RecipeType.SMELTING, input, level)
                    .map(recipe -> recipe.value().assemble(input))
                    .filter(result -> !result.isEmpty());
        });
    }
}
