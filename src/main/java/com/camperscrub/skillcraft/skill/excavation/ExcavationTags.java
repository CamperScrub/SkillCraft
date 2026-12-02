package com.camperscrub.skillcraft.skill.excavation;

import com.camperscrub.skillcraft.SkillCraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public final class ExcavationTags {

    private ExcavationTags() {
    }

    /**
     * Blocks that Excavation Yield works on: the ones Excavation gives XP for. Filled from
     * {@code data/skillcraft/tags/block/excavation_yield.json}, so modpacks can add their own.
     */
    public static final TagKey<Block> EXCAVATION_YIELD = TagKey.create(Registries.BLOCK, SkillCraft.id("excavation_yield"));

    /**
     * Blocks Ground Pound digs out: dirt, sand, gravel, clay and soul sand. Filled from
     * {@code data/skillcraft/tags/block/ground_poundable.json}.
     */
    public static final TagKey<Block> GROUND_POUNDABLE = TagKey.create(Registries.BLOCK, SkillCraft.id("ground_poundable"));
}