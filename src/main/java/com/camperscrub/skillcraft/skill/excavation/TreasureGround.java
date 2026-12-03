package com.camperscrub.skillcraft.skill.excavation;

import com.camperscrub.skillcraft.SkillCraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * One kind of ground and what it hides: which blocks count as it, and its loot table for each
 * tier. Both live in datapack files, so modpacks can change the blocks and the items.
 *
 * @param id     "farmland", "desert"… (also the folder of its loot tables)
 * @param blocks {@code data/skillcraft/tags/block/treasure/<id>.json}
 */
public record TreasureGround(String id, TagKey<Block> blocks) {

    public static TreasureGround of(String id) {
        return new TreasureGround(id, TagKey.create(Registries.BLOCK, SkillCraft.id("treasure/" + id)));
    }

    /** {@code data/skillcraft/loot_table/treasure/<ground>/<tier>.json} */
    public ResourceKey<LootTable> lootTable(TreasureTier tier) {
        return lootTable(id, tier);
    }

    /**
     * {@code data/skillcraft/loot_table/treasure/<folder>/<tier>.json}: a ground's table, or a
     * tree node's own (Gold Digger, Fossil Hunter).
     */
    public static ResourceKey<LootTable> lootTable(String folder, TreasureTier tier) {
        return ResourceKey.create(Registries.LOOT_TABLE, SkillCraft.id("treasure/" + folder + "/" + tier.id()));
    }
}