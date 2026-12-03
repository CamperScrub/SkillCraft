package com.camperscrub.skillcraft.skill.excavation;

import com.camperscrub.skillcraft.data.PlacedBlockTracker;
import com.camperscrub.skillcraft.drops.NaturalBreak;
import com.camperscrub.skillcraft.drops.RecipeResults;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.tree.TreeService;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;

import java.util.List;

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
    private final RecipeResults smelting = RecipeResults.smelting();

    public Glassblower(TreeService trees, PlacedBlockTracker placedBlocks) {
        this.trees = trees;
        this.placedBlocks = placedBlocks;
    }

    public void register() {
        NaturalBreak.listen(placedBlocks, this::onDrops);
        smelting.register();
    }

    private void onDrops(NaturalBreak broken, LootContext context, List<ItemStack> drops) {
        if (broken.state().is(BlockTags.SAND)
                && trees.isOn(broken.player(), Skill.EXCAVATION, ExcavationNodes.GLASSBLOWER)) {
            smelting.convert(context.getLevel(), drops, drop -> true);
        }
    }
}
