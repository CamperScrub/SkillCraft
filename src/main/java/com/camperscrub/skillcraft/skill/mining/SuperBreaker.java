package com.camperscrub.skillcraft.skill.mining;

import com.camperscrub.skillcraft.ability.GatheringAbility;
import com.camperscrub.skillcraft.skill.Skill;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;

/**
 * Mining's super ability, readied with a pickaxe. While active: near-instant mining of anything a
 * pickaxe is the right tool for, bonus Mining Yield, and Ore Sense ({@link OreSense}).
 */
public final class SuperBreaker extends GatheringAbility {

    public SuperBreaker() {
        super("super_breaker", Skill.MINING, ItemTags.PICKAXES, BlockTags.MINEABLE_WITH_PICKAXE);
    }
}
