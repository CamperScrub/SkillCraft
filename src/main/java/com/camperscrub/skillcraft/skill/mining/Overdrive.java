package com.camperscrub.skillcraft.skill.mining;

import com.camperscrub.skillcraft.ability.AbilityService;
import com.camperscrub.skillcraft.ability.SuperAbility;
import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.data.PlacedBlockTracker;
import com.camperscrub.skillcraft.perk.AbilityExtender;
import com.camperscrub.skillcraft.tree.TreeService;

/**
 * Mining's Overdrive node (an either/or with Detonate): each natural ore mined during Super Breaker
 * adds half a second to it, up to 10 extra seconds per activation. Vein Miner ores count too.
 */
public final class Overdrive {

    /** Ticks per ore, from the config. */
    public static long ticksPerOre() {
        return Config.get().mining.overdriveTicksPerOre;
    }

    public static long maxExtraTicks() {
        return Config.get().mining.overdriveMaxTicks;
    }

    private Overdrive() {
    }

    public static AbilityExtender create(AbilityService abilities, SuperAbility superBreaker, TreeService trees,
                                         PlacedBlockTracker placedBlocks) {
        return new AbilityExtender(abilities, superBreaker, trees, MiningNodes.OVERDRIVE, MiningTags.MINING_YIELD,
                Overdrive::ticksPerOre, Overdrive::maxExtraTicks, placedBlocks);
    }

    /** Ticks one more ore adds when {@code alreadyAdded} have been added this activation. Pure logic. */
    public static long ticksToAdd(long alreadyAdded) {
        return AbilityExtender.ticksToAdd(alreadyAdded, ticksPerOre(), maxExtraTicks());
    }
}
