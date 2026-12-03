package com.camperscrub.skillcraft.drops;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Predicate;

/**
 * What a recipe makes of an item, read from the server's recipe book so datapacks and mods are
 * followed, looked up once per item and remembered until datapacks reload. Smelter's Touch and
 * Glassblower use furnace results; Sawmill uses the crafting grid. Server thread only.
 */
public final class RecipeResults {

    private final BiFunction<ServerLevel, Item, Optional<ItemStack>> lookup;
    private final Map<Item, Optional<ItemStack>> results = new HashMap<>();

    private RecipeResults(BiFunction<ServerLevel, Item, Optional<ItemStack>> lookup) {
        this.lookup = lookup;
    }

    /** What a furnace (not a blast furnace or smoker) makes of one item. */
    public static RecipeResults smelting() {
        return new RecipeResults((level, item) -> {
            SingleRecipeInput input = new SingleRecipeInput(new ItemStack(item));
            return level.getServer().getRecipeManager().getRecipeFor(RecipeType.SMELTING, input, level)
                    .map(recipe -> recipe.value().assemble(input))
                    .filter(result -> !result.isEmpty());
        });
    }

    /** What one item alone in the crafting grid makes, if the result passes {@code keep}. */
    public static RecipeResults crafting(Predicate<ItemStack> keep) {
        return new RecipeResults((level, item) -> {
            CraftingInput input = CraftingInput.of(1, 1, List.of(new ItemStack(item)));
            return level.getServer().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level)
                    .map(recipe -> recipe.value().assemble(input))
                    .filter(result -> !result.isEmpty() && keep.test(result));
        });
    }

    /** Forgets everything when datapacks reload, since the recipes may have changed. */
    public void register() {
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resources, success) -> results.clear());
    }

    /** What the recipe makes of one {@code item}, or empty if there's no recipe for it. */
    public Optional<ItemStack> resultFor(ServerLevel level, Item item) {
        return results.computeIfAbsent(item, key -> lookup.apply(level, key));
    }

    /**
     * Swaps each drop that {@code eligible} allows and that has a recipe for what the recipe
     * makes, keeping the count: 3 raw iron become 3 iron ingots.
     *
     * @return true if anything was swapped
     */
    public boolean convert(ServerLevel level, List<ItemStack> drops, Predicate<ItemStack> eligible) {
        boolean changed = false;
        for (int i = 0; i < drops.size(); i++) {
            ItemStack drop = drops.get(i);
            if (!eligible.test(drop)) {
                continue;
            }
            Optional<ItemStack> result = resultFor(level, drop.getItem());
            if (result.isPresent()) {
                drops.set(i, result.get().copyWithCount(result.get().getCount() * drop.getCount()));
                changed = true;
            }
        }
        return changed;
    }
}
