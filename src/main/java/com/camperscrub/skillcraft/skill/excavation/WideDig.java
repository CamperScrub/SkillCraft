package com.camperscrub.skillcraft.skill.excavation;

import com.camperscrub.skillcraft.ability.AbilityService;
import com.camperscrub.skillcraft.ability.SuperAbility;
import com.camperscrub.skillcraft.data.PlacedBlockTracker;
import com.camperscrub.skillcraft.perk.AreaBreaker;
import com.camperscrub.skillcraft.perk.ChainBreaker;
import com.camperscrub.skillcraft.tree.TreeService;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;

/**
 * Excavation's level 750 capstone: while Giga Drill Breaker is active, digging a block also digs
 * the 8 around it, in a 3×3 square facing the way the player is looking. Only shovel blocks
 * break, never a block with contents (suspicious sand) or one a player placed. Every block goes
 * through the shared chain, so treasure, XP and Yield apply to each.
 */
public final class WideDig {

    private WideDig() {
    }

    public static AreaBreaker create(AbilityService abilities, SuperAbility gigaDrillBreaker, TreeService trees,
                                     ChainBreaker chain, PlacedBlockTracker placedBlocks) {
        return new AreaBreaker(abilities, gigaDrillBreaker, trees, ExcavationNodes.WIDE_DIG, ItemTags.SHOVELS,
                BlockTags.MINEABLE_WITH_SHOVEL, chain, placedBlocks);
    }
}
