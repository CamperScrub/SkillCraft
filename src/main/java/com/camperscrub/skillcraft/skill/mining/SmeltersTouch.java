package com.camperscrub.skillcraft.skill.mining;

import com.camperscrub.skillcraft.data.PlacedBlockTracker;
import com.camperscrub.skillcraft.drops.NaturalBreak;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.tree.TreeService;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Mining's Smelter's Touch node (an either/or with Magnetism): iron, gold and copper ores drop
 * ingots instead of raw metal.
 *
 * <p>Register this before {@code YieldDropHandler}, so Yield copies the ingots.
 */
public final class SmeltersTouch {

    /** Raw metal → what smelting it gives. */
    public static final Map<Item, Item> SMELTED = Map.of(
            Items.RAW_IRON, Items.IRON_INGOT,
            Items.RAW_GOLD, Items.GOLD_INGOT,
            Items.RAW_COPPER, Items.COPPER_INGOT);

    private final TreeService trees;
    private final PlacedBlockTracker placedBlocks;

    public SmeltersTouch(TreeService trees, PlacedBlockTracker placedBlocks) {
        this.trees = trees;
        this.placedBlocks = placedBlocks;
    }

    public void register() {
        LootTableEvents.MODIFY_DROPS.register(this::onDrops);
    }

    private void onDrops(Holder<LootTable> table, LootContext context, List<ItemStack> drops) {
        if (drops.isEmpty()) {
            return;
        }
        Optional<NaturalBreak> found = NaturalBreak.from(table, context, placedBlocks);
        if (found.isEmpty() || trees.rank(found.get().player(), Skill.MINING, MiningNodes.SMELTERS_TOUCH) == 0) {
            return;
        }
        boolean smelted = false;
        for (int i = 0; i < drops.size(); i++) {
            Item ingot = SMELTED.get(drops.get(i).getItem());
            if (ingot != null) {
                drops.set(i, new ItemStack(ingot, drops.get(i).getCount()));
                smelted = true;
            }
        }
        if (smelted) {
            Vec3 centre = Vec3.atCenterOf(found.get().pos());
            context.getLevel().sendParticles(ParticleTypes.FLAME, centre.x, centre.y, centre.z, 6, 0.25, 0.25, 0.25, 0.01);
        }
    }
}
