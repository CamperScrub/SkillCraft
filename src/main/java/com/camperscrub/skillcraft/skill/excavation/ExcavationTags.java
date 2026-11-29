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
}