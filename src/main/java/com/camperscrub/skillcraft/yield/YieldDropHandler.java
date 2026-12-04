package com.camperscrub.skillcraft.yield;

import com.camperscrub.skillcraft.data.PlacedBlockTracker;
import com.camperscrub.skillcraft.drops.NaturalBreak;
import com.camperscrub.skillcraft.proc.ProcKey;
import com.camperscrub.skillcraft.skill.herbalism.HerbalismTags;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;

import java.util.List;

/**
 * Adds extra copies of a block's drops when the player who broke it has Yield.
 *
 * <p>Runs after the block's loot table has rolled ({@link NaturalBreak#listen}). Fortune and Silk
 * Touch are already applied by then, so we copy exactly what dropped.
 */
public final class YieldDropHandler {

    private final List<YieldSource> sources;
    private final YieldRoller roller;
    private final PlacedBlockTracker placedBlocks;

    public YieldDropHandler(List<YieldSource> sources, YieldRoller roller, PlacedBlockTracker placedBlocks) {
        this.sources = List.copyOf(sources);
        this.roller = roller;
        this.placedBlocks = placedBlocks;
    }

    public void register() {
        NaturalBreak.listen(placedBlocks, this::onDrops);
    }

    private void onDrops(NaturalBreak broken, LootContext context, List<ItemStack> drops) {
        double yield = 0;
        for (YieldSource source : sources) {
            yield += source.yieldFor(broken.player(), broken.state());
        }
        if (yield <= 0) {
            return;
        }

        // One counter per kind of drop, so cheap ores never build up the chance for rare ones.
        ItemStack first = drops.stream().filter(YieldDropHandler::isCopied).findFirst().orElse(null);
        if (first == null) {
            return;
        }
        String dropId = BuiltInRegistries.ITEM.getKey(first.getItem()).toString();
        int copies = roller.extraCopies(broken.player().getUUID(), new ProcKey("yield", dropId), yield);
        addCopies(drops, copies);
    }

    /** Yield copies the produce, not the seeds, so a field doesn't bury you in seeds. */
    private static boolean isCopied(ItemStack stack) {
        return !stack.is(HerbalismTags.SEEDS);
    }

    private static void addCopies(List<ItemStack> drops, int copies) {
        List<ItemStack> original = List.copyOf(drops);
        for (int i = 0; i < copies; i++) {
            for (ItemStack stack : original) {
                if (isCopied(stack)) {
                    drops.add(stack.copy());
                }
            }
        }
    }
}