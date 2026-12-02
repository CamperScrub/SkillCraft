package com.camperscrub.skillcraft.skill.excavation;

import com.camperscrub.skillcraft.config.Config;

import java.util.function.DoubleSupplier;
import com.camperscrub.skillcraft.SkillCraft;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.tree.TreeService;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.Optional;
import java.util.Set;

/**
 * A tree node that adds its own items to some treasure tiers, on every ground: Gold Digger (gold
 * nuggets and ingots in Common and Uncommon) and Fossil Hunter (bones and bone blocks in Common).
 * The items live in {@code data/skillcraft/loot_table/treasure/<id>/<tier>.json}, so they're
 * data-driven like the rest of the treasure.
 *
 * <p>"Joining" a tier's table works like one more option in it: a find of that tier uses this
 * table instead with a 25% chance (the ground tables have three or so options each).
 */
public record TreasureTableSwap(TreeService trees, String node, Set<TreasureTier> tiers, DoubleSupplier chance) {

    /** The chance from the config (25% by default). */
    public static double joinChance() {
        return Config.get().excavation.treasureSwapChance;
    }

    public static TreasureTableSwap of(TreeService trees, String node, Set<TreasureTier> tiers) {
        return new TreasureTableSwap(trees, node, Set.copyOf(tiers), TreasureTableSwap::joinChance);
    }

    /** The table to use instead for this find, if the player owns the node and the roll hits. */
    public Optional<ResourceKey<LootTable>> tableFor(ServerPlayer player, TreasureTier tier, RandomSource random) {
        if (!tiers.contains(tier) || trees.rank(player, Skill.EXCAVATION, node) == 0 || random.nextDouble() >= chance.getAsDouble()) {
            return Optional.empty();
        }
        return Optional.of(ResourceKey.create(Registries.LOOT_TABLE, SkillCraft.id("treasure/" + node + "/" + tier.id())));
    }
}
