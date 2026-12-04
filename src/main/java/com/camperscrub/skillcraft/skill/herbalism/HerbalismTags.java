package com.camperscrub.skillcraft.skill.herbalism;

import com.camperscrub.skillcraft.SkillCraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/**
 * Tags Herbalism reads, filled from {@code data/skillcraft/tags/}, so modpacks can add their own
 * crops and plants.
 */
public final class HerbalismTags {

    private HerbalismTags() {
    }

    /** Crops that grow through ages and are harvested when ripe: wheat, carrots, nether wart, and so on. */
    public static final TagKey<Block> CROPS = block("herbalism_crops");
    /** Everything Herbalism Yield works on: ripe crops and natural plants. */
    public static final TagKey<Block> YIELD = block("herbalism_yield");
    public static final TagKey<Block> ROOT_CROPS = block("root_crops");
    public static final TagKey<Block> GOURDS = block("gourds");
    /** Plants that grow in a column: Green Fingers' Reap takes the top and leaves the base. */
    public static final TagKey<Block> STACKED = block("stacked_plants");
    /** Seeds: Yield never copies them, and Mulcher turns spare ones into bone meal. */
    public static final TagKey<Item> SEEDS = TagKey.create(Registries.ITEM, SkillCraft.id("seeds"));

    private static TagKey<Block> block(String path) {
        return TagKey.create(Registries.BLOCK, SkillCraft.id(path));
    }
}
