package com.camperscrub.skillcraft.skill.mining;

import com.camperscrub.skillcraft.data.PlacedBlockTracker;
import com.camperscrub.skillcraft.drops.NaturalBreak;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.tree.TreeService;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Mining's Smelter's Touch node (an either/or with Magnetism): whatever an ore drops that a
 * furnace can cook comes out cooked. Raw iron, gold and copper become ingots, and so does any
 * modded raw ore with a furnace recipe. Only furnace (smelting) recipes count, not blast furnace
 * ones, so a blasting-only recipe leaves the drop alone. An ore block dropped by Silk Touch is
 * left as it is. The recipes are read from the server's
 * recipe book, so datapacks and mods are followed.
 *
 * <p>Register this before {@code YieldDropHandler}, so Yield copies the cooked items.
 */
public final class SmeltersTouch {

    private final TreeService trees;
    private final PlacedBlockTracker placedBlocks;
    /** Item → what a furnace makes of it, or empty. Cleared when datapacks reload. */
    private final Map<Item, Optional<ItemStack>> smelted = new HashMap<>();

    public SmeltersTouch(TreeService trees, PlacedBlockTracker placedBlocks) {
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
        if (found.isEmpty() || !found.get().state().is(MiningTags.MINING_YIELD)
                || trees.rank(found.get().player(), Skill.MINING, MiningNodes.SMELTERS_TOUCH) == 0) {
            return;
        }
        ServerLevel level = context.getLevel();
        Item oreBlock = found.get().state().getBlock().asItem();
        boolean cooked = false;
        for (int i = 0; i < drops.size(); i++) {
            ItemStack drop = drops.get(i);
            if (drop.is(oreBlock)) {
                continue; // Silk Touch: the player wanted the ore block itself
            }
            Optional<ItemStack> result = smeltedFor(level, drop.getItem());
            if (result.isPresent()) {
                drops.set(i, result.get().copyWithCount(result.get().getCount() * drop.getCount()));
                cooked = true;
            }
        }
        if (cooked) {
            Vec3 centre = Vec3.atCenterOf(found.get().pos());
            level.sendParticles(ParticleTypes.FLAME, centre.x, centre.y, centre.z, 6, 0.25, 0.25, 0.25, 0.01);
        }
    }

    /** What a furnace makes of {@code item}, looked up once and remembered. */
    private Optional<ItemStack> smeltedFor(ServerLevel level, Item item) {
        return smelted.computeIfAbsent(item, key -> {
            SingleRecipeInput input = new SingleRecipeInput(new ItemStack(key));
            return level.getServer().getRecipeManager().getRecipeFor(RecipeType.SMELTING, input, level)
                    .map(recipe -> recipe.value().assemble(input))
                    .filter(result -> !result.isEmpty());
        });
    }
}
