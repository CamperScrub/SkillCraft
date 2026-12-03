package com.camperscrub.skillcraft.skill.mining;

import com.camperscrub.skillcraft.data.PlacedBlockTracker;
import com.camperscrub.skillcraft.drops.NaturalBreak;
import com.camperscrub.skillcraft.drops.RecipeResults;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.tree.TreeService;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Mining's Smelter's Touch node (an either/or with Magnetism): whatever an ore drops that a
 * furnace can cook comes out cooked. Raw iron, gold and copper become ingots, and so does any
 * modded raw ore with a furnace recipe. Only furnace (smelting) recipes count, not blast furnace
 * ones, so a blasting-only recipe leaves the drop alone. An ore block dropped by Silk Touch is
 * left as it is. The recipes are read from the server's recipe book, so datapacks and mods are
 * followed.
 *
 * <p>Register this before {@code YieldDropHandler}, so Yield copies the cooked items.
 */
public final class SmeltersTouch {

    private final TreeService trees;
    private final PlacedBlockTracker placedBlocks;
    private final RecipeResults smelting = RecipeResults.smelting();

    public SmeltersTouch(TreeService trees, PlacedBlockTracker placedBlocks) {
        this.trees = trees;
        this.placedBlocks = placedBlocks;
    }

    public void register() {
        NaturalBreak.listen(placedBlocks, this::onDrops);
        smelting.register();
    }

    private void onDrops(NaturalBreak broken, LootContext context, List<ItemStack> drops) {
        if (!broken.state().is(MiningTags.MINING_YIELD)
                || trees.rank(broken.player(), Skill.MINING, MiningNodes.SMELTERS_TOUCH) == 0) {
            return;
        }
        ServerLevel level = context.getLevel();
        Item oreBlock = broken.state().getBlock().asItem();
        // Silk Touch: the player wanted the ore block itself
        if (smelting.convert(level, drops, drop -> !drop.is(oreBlock))) {
            Vec3 centre = Vec3.atCenterOf(broken.pos());
            level.sendParticles(ParticleTypes.FLAME, centre.x, centre.y, centre.z, 6, 0.25, 0.25, 0.25, 0.01);
        }
    }
}
