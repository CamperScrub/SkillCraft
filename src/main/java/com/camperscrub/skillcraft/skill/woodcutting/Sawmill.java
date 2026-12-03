package com.camperscrub.skillcraft.skill.woodcutting;

import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.data.PlacedBlockTracker;
import com.camperscrub.skillcraft.drops.NaturalBreak;
import com.camperscrub.skillcraft.drops.RecipeResults;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.tree.TreeService;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;

import java.util.List;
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
    /** Log → the planks its crafting recipe gives. */
    private final RecipeResults planks = RecipeResults.crafting(result -> result.is(ItemTags.PLANKS));

    public Sawmill(TreeService trees, PlacedBlockTracker placedBlocks) {
        this.trees = trees;
        this.placedBlocks = placedBlocks;
    }

    public void register() {
        NaturalBreak.listen(placedBlocks, this::onDrops);
        planks.register();
    }

    private void onDrops(NaturalBreak broken, LootContext context, List<ItemStack> drops) {
        if (!broken.state().is(WoodcuttingTags.WOODCUTTING_YIELD)
                || !trees.isOn(broken.player(), Skill.WOODCUTTING, WoodcuttingNodes.SAWMILL)) {
            return;
        }
        ServerLevel level = context.getLevel();
        for (int i = 0; i < drops.size(); i++) {
            ItemStack drop = drops.get(i);
            Optional<ItemStack> plank = planks.resultFor(level, drop.getItem());
            if (plank.isPresent()) {
                drops.set(i, plank.get().copyWithCount(drop.getCount() * planksPerLog()));
            }
        }
    }
}
