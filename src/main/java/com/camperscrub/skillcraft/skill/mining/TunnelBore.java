package com.camperscrub.skillcraft.skill.mining;

import com.camperscrub.skillcraft.ability.AbilityService;
import com.camperscrub.skillcraft.ability.SuperAbility;
import com.camperscrub.skillcraft.data.PlacedBlockTracker;
import com.camperscrub.skillcraft.perk.AreaBreaker;
import com.camperscrub.skillcraft.perk.ChainBreaker;
import com.camperscrub.skillcraft.tree.TreeService;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;

/**
 * Mining's level 750 capstone: while Super Breaker is active, mining a block also breaks the 8
 * around it, in a 3×3 square facing the way the player is looking. Only pickaxe blocks break, never
 * a block with contents (a chest, a furnace) or one a player placed.
 */
public final class TunnelBore {

    private TunnelBore() {
    }

    public static AreaBreaker create(AbilityService abilities, SuperAbility superBreaker, TreeService trees,
                                     ChainBreaker chain, PlacedBlockTracker placedBlocks) {
        return new AreaBreaker(abilities, superBreaker, trees, MiningNodes.TUNNEL_BORE, ItemTags.PICKAXES,
                BlockTags.MINEABLE_WITH_PICKAXE, chain, placedBlocks);
    }
}
