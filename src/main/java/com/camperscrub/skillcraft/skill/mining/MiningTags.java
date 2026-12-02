package com.camperscrub.skillcraft.skill.mining;

import com.camperscrub.skillcraft.SkillCraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

/** Mining's block tags. Each is filled from {@code data/skillcraft/tags/block/}, so modpacks can add their own. */
public final class MiningTags {

    private MiningTags() {
    }

    /** Valuable blocks that Mining Yield works on (and Vein Miner, Jackpot and Overdrive count as ores). */
    public static final TagKey<Block> MINING_YIELD = tag("mining_yield");

    /** Diamond, emerald and lapis ores, for Gem Sense. */
    public static final TagKey<Block> GEM_ORES = tag("gem_ores");

    /** Deepslate ores, for Deepslate Riches. */
    public static final TagKey<Block> DEEPSLATE_ORES = tag("deepslate_ores");

    /** What Detonate can blow up: natural stone and ores, never anything a player would build with on purpose. */
    public static final TagKey<Block> DETONATABLE = tag("detonatable");

    private static TagKey<Block> tag(String path) {
        return TagKey.create(Registries.BLOCK, SkillCraft.id(path));
    }
}
