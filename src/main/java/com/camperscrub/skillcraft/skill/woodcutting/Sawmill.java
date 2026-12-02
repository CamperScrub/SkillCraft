package com.camperscrub.skillcraft.skill.woodcutting;

import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.data.PlacedBlockTracker;
import com.camperscrub.skillcraft.drops.NaturalBreak;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.tree.TreeService;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Woodcutting's Sawmill node, which the player can switch off and on: natural logs and stems
 * (Nether ones included) drop planks instead, 5 per log (one more than crafting gives).
 *
 * <p>Which planks a log makes comes from the crafting recipes, so it's data-driven: modded logs
 * and datapack recipes work, and anything with no planks recipe (mushroom blocks) drops normally.
 *
 * <p>Register this after {@code YieldDropHandler}, so Yield's extra logs become planks too.
 */
public final class Sawmill {

    public static int planksPerLog() {
        return Config.get().woodcutting.sawmillPlanksPerLog;
    }

    private final TreeService trees;
    private final PlacedBlockTracker placedBlocks;
    /** Log item → the planks its crafting recipe gives, or empty. Cleared when datapacks reload. */
    private final Map<Item, Optional<Item>> planks = new HashMap<>();

    public Sawmill(TreeService trees, PlacedBlockTracker placedBlocks) {
        this.trees = trees;
        this.placedBlocks = placedBlocks;
    }

    public void register() {
        LootTableEvents.MODIFY_DROPS.register(this::onDrops);
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resources, success) -> planks.clear());
    }

    private void onDrops(Holder<LootTable> table, LootContext context, List<ItemStack> drops) {
        if (drops.isEmpty()) {
            return;
        }
        Optional<NaturalBreak> found = NaturalBreak.from(table, context, placedBlocks);
        if (found.isEmpty() || !found.get().state().is(WoodcuttingTags.WOODCUTTING_YIELD)
                || !trees.isOn(found.get().player(), Skill.WOODCUTTING, WoodcuttingNodes.SAWMILL)) {
            return;
        }
        ServerLevel level = context.getLevel();
        for (int i = 0; i < drops.size(); i++) {
            ItemStack drop = drops.get(i);
            Optional<Item> plank = planksFor(level, drop.getItem());
            if (plank.isPresent()) {
                drops.set(i, new ItemStack(plank.get(), drop.getCount() * planksPerLog()));
            }
        }
    }

    private Optional<Item> planksFor(ServerLevel level, Item log) {
        return planks.computeIfAbsent(log, item -> {
            CraftingInput input = CraftingInput.of(1, 1, List.of(new ItemStack(item)));
            return level.getServer().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level)
                    .map(recipe -> recipe.value().assemble(input))
                    .filter(result -> result.is(ItemTags.PLANKS))
                    .map(ItemStack::getItem);
        });
    }
}
