package com.camperscrub.skillcraft.skill.herbalism;

import com.camperscrub.skillcraft.data.PlacedBlockTracker;
import com.camperscrub.skillcraft.drops.NaturalBreak;
import com.camperscrub.skillcraft.proc.ProcKey;
import com.camperscrub.skillcraft.proc.ProcRoller;
import com.camperscrub.skillcraft.tree.TreeService;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;

import java.util.Iterator;
import java.util.List;

/**
 * The drop perks of Herbalism's Harvester and Grower branches, run on every harvest of a natural
 * plant after Yield has copied the produce: Mulcher turns spare seeds into bone meal,
 * Cross-Pollination adds a seed of another crop, and Gatherer's Pouch moves the produce into the
 * inventory. In that order, so Mulcher doesn't eat Cross-Pollination's seed and the Pouch also
 * takes Mulcher's bone meal. The one seed (or carrot) Reap is about to replant is set aside first.
 */
public final class HarvestDrops {

    private static final List<Item> CROSS_SEEDS = List.of(Items.WHEAT_SEEDS, Items.BEETROOT_SEEDS,
            Items.MELON_SEEDS, Items.PUMPKIN_SEEDS);
    private static final ProcKey CROSS_KEY = new ProcKey("cross_pollination", "seed");

    private final TreeService trees;
    private final Harvester harvester;
    private final ProcRoller procs;
    private final PlacedBlockTracker placedBlocks;
    private final SeedMulcher mulcher = new SeedMulcher();

    public HarvestDrops(TreeService trees, Harvester harvester, ProcRoller procs, PlacedBlockTracker placedBlocks) {
        this.trees = trees;
        this.harvester = harvester;
        this.procs = procs;
        this.placedBlocks = placedBlocks;
    }

    public void register() {
        NaturalBreak.listen(placedBlocks, this::onDrops);
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> mulcher.forget(handler.getPlayer().getUUID()));
    }

    private void onDrops(NaturalBreak broken, LootContext context, List<ItemStack> drops) {
        BlockState state = broken.state();
        if (!state.is(HerbalismTags.YIELD) || !Crops.isHarvestable(state)) {
            return;
        }
        ServerPlayer player = broken.player();
        ItemStack kept = setAsideReplant(drops);
        if (trees.isOn(player, HerbalismNodes.MULCHER)) {
            mulch(player, drops);
        }
        int pollination = trees.rank(player, HerbalismNodes.CROSS_POLLINATION);
        if (pollination > 0 && Crops.isCrop(state)
                && procs.roll(player.getUUID(), CROSS_KEY, HerbalismNodes.crossPollinationChance(pollination))) {
            crossPollinate(player, state, drops);
        }
        if (trees.isOn(player, HerbalismNodes.GATHERERS_POUCH)) {
            pouch(player, drops);
        }
        if (!kept.isEmpty()) {
            drops.addFirst(kept);
        }
    }

    /** Takes one of the item Reap will replant out of the drops, so no perk touches it; empty if not reaping. */
    private ItemStack setAsideReplant(List<ItemStack> drops) {
        Item seed = harvester.reapSeed();
        if (seed != null) {
            for (ItemStack drop : drops) {
                if (drop.is(seed) && !drop.isEmpty()) {
                    return drop.split(1);
                }
            }
        }
        return ItemStack.EMPTY;
    }

    private void mulch(ServerPlayer player, List<ItemStack> drops) {
        int seeds = 0;
        for (Iterator<ItemStack> it = drops.iterator(); it.hasNext(); ) {
            ItemStack drop = it.next();
            if (drop.is(HerbalismTags.SEEDS)) {
                seeds += drop.getCount();
                it.remove();
            }
        }
        int boneMeal = mulcher.add(player.getUUID(), seeds, HerbalismNodes.seedsPerBoneMeal());
        if (boneMeal > 0) {
            drops.add(new ItemStack(Items.BONE_MEAL, boneMeal));
        }
    }

    private static void crossPollinate(ServerPlayer player, BlockState state, List<ItemStack> drops) {
        Item own = state.getBlock().asItem();
        List<Item> others = CROSS_SEEDS.stream().filter(seed -> seed != own).toList();
        Item seed = others.get(player.getRandom().nextInt(others.size()));
        drops.add(new ItemStack(seed));
    }

    /** Moves produce (not seeds) into the inventory; whatever doesn't fit stays in the drops. */
    private static void pouch(ServerPlayer player, List<ItemStack> drops) {
        boolean took = false;
        for (Iterator<ItemStack> it = drops.iterator(); it.hasNext(); ) {
            ItemStack drop = it.next();
            if (drop.is(HerbalismTags.SEEDS)) {
                continue;
            }
            int before = drop.getCount();
            player.getInventory().add(drop);
            took |= drop.getCount() < before;
            if (drop.isEmpty()) {
                it.remove();
            }
        }
        if (took) {
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2f, 1.4f);
        }
    }
}
