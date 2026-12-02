package com.camperscrub.skillcraft.skill.woodcutting;

import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.data.PlacedBlockTracker;
import com.camperscrub.skillcraft.drops.NaturalBreak;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.tree.TreeService;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.Holder;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Woodcutting's Orchardist and Forager nodes (an either/or pair). Natural leaves a player breaks
 * (including ones Leaf Fall drops for them) roll their loot table twice more, keeping only apples
 * (Orchardist) or sticks and saplings (Forager) from the extra rolls. So those drop 3× as often,
 * with Fortune and the leaf type's own odds still applying, and modded leaves work too.
 */
public final class LeafBonus {

    public static int extraRolls() {
        return Config.get().woodcutting.leafBonusExtraRolls;
    }

    private static final Predicate<ItemStack> APPLES = stack -> stack.is(Items.APPLE);
    private static final Predicate<ItemStack> STICKS_AND_SAPLINGS =
            stack -> stack.is(Items.STICK) || stack.is(ItemTags.SAPLINGS);

    private final TreeService trees;
    private final PlacedBlockTracker placedBlocks;
    /** True while re-rolling, so the extra rolls don't roll again. */
    private boolean rolling;

    public LeafBonus(TreeService trees, PlacedBlockTracker placedBlocks) {
        this.trees = trees;
        this.placedBlocks = placedBlocks;
    }

    public void register() {
        LootTableEvents.MODIFY_DROPS.register(this::onDrops);
    }

    private void onDrops(Holder<LootTable> table, LootContext context, List<ItemStack> drops) {
        if (rolling) {
            return;
        }
        Optional<NaturalBreak> found = NaturalBreak.from(table, context, placedBlocks);
        if (found.isEmpty() || !found.get().state().is(BlockTags.LEAVES)) {
            return;
        }
        Predicate<ItemStack> keep;
        if (trees.rank(found.get().player(), Skill.WOODCUTTING, WoodcuttingNodes.ORCHARDIST) > 0) {
            keep = APPLES;
        } else if (trees.rank(found.get().player(), Skill.WOODCUTTING, WoodcuttingNodes.FORAGER) > 0) {
            keep = STICKS_AND_SAPLINGS;
        } else {
            return;
        }
        List<ItemStack> extra = new ArrayList<>();
        rolling = true;
        try {
            for (int i = 0; i < extraRolls(); i++) {
                table.value().getRandomItemsRaw(context, stack -> {
                    if (keep.test(stack)) {
                        extra.add(stack);
                    }
                });
            }
        } finally {
            rolling = false;
        }
        drops.addAll(extra);
    }
}
