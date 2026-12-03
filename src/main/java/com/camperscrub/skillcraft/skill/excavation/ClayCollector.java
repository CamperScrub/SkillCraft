package com.camperscrub.skillcraft.skill.excavation;

import com.camperscrub.skillcraft.data.PlacedBlockTracker;
import com.camperscrub.skillcraft.drops.NaturalBreak;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.tree.TreeService;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootContext;

import java.util.List;

/**
 * Excavation's Clay Collector node: natural clay blocks drop 1 more clay ball per rank. Not with
 * Silk Touch, which drops the clay block itself.
 *
 * <p>Register this before {@code YieldDropHandler}, so Yield copies the extra balls too.
 */
public final class ClayCollector {

    private final TreeService trees;
    private final PlacedBlockTracker placedBlocks;

    public ClayCollector(TreeService trees, PlacedBlockTracker placedBlocks) {
        this.trees = trees;
        this.placedBlocks = placedBlocks;
    }

    public void register() {
        NaturalBreak.listen(placedBlocks, this::onDrops);
    }

    private void onDrops(NaturalBreak broken, LootContext context, List<ItemStack> drops) {
        if (!broken.state().is(Blocks.CLAY) || drops.stream().noneMatch(stack -> stack.is(Items.CLAY_BALL))) {
            return;
        }
        int rank = trees.rank(broken.player(), Skill.EXCAVATION, ExcavationNodes.CLAY_COLLECTOR);
        if (rank > 0) {
            drops.add(new ItemStack(Items.CLAY_BALL, rank * ExcavationNodes.clayCollectorBalls()));
        }
    }
}
