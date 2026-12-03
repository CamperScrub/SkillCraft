package com.camperscrub.skillcraft.skill.woodcutting;

import com.camperscrub.skillcraft.ability.GatheringAbility;
import com.camperscrub.skillcraft.skill.Skill;
import net.minecraft.tags.ItemTags;

/**
 * Woodcutting's super ability, readied with an axe. While active: near-instant chopping of
 * Woodcutting Yield blocks (only logs, not everything an axe can mine), bonus Woodcutting Yield
 * and XP orbs from logs ({@link LumberFrenzyOrbs}).
 */
public final class LumberFrenzy extends GatheringAbility {

    public LumberFrenzy() {
        super("lumber_frenzy", Skill.WOODCUTTING, ItemTags.AXES, WoodcuttingTags.WOODCUTTING_YIELD);
    }
}
