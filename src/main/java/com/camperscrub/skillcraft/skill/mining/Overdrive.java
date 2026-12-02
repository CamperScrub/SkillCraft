package com.camperscrub.skillcraft.skill.mining;

import com.camperscrub.skillcraft.ability.AbilityService;
import com.camperscrub.skillcraft.ability.SuperAbility;
import com.camperscrub.skillcraft.data.PlacedBlockTracker;
import com.camperscrub.skillcraft.perk.AbilityExtender;
import com.camperscrub.skillcraft.tree.TreeService;

/**
 * Mining's Overdrive node (an either/or with Detonate): each natural ore mined during Super Breaker
 * adds half a second to it, up to 10 extra seconds per activation. Vein Miner ores count too.
 */
public final class Overdrive {

    public static final long TICKS_PER_ORE = 10;
    public static final long MAX_EXTRA_TICKS = 200;

    private Overdrive() {
    }

    public static AbilityExtender create(AbilityService abilities, SuperAbility superBreaker, TreeService trees,
                                         PlacedBlockTracker placedBlocks) {
        return new AbilityExtender(abilities, superBreaker, trees, MiningNodes.OVERDRIVE, MiningTags.MINING_YIELD,
                TICKS_PER_ORE, MAX_EXTRA_TICKS, placedBlocks);
    }

    /** Ticks one more ore adds when {@code alreadyAdded} have been added this activation. Pure logic. */
    public static long ticksToAdd(long alreadyAdded) {
        return AbilityExtender.ticksToAdd(alreadyAdded, TICKS_PER_ORE, MAX_EXTRA_TICKS);
    }
}
