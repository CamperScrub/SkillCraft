package com.camperscrub.skillcraft.skill.excavation;

import com.camperscrub.skillcraft.ability.GatheringAbility;
import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.skill.Skill;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;

/**
 * Excavation's super ability, readied with a shovel. While active: near-instant digging of
 * anything a shovel is the right tool for, +100 Treasure Find so every treasure tier's chance is
 * doubled, and bonus Excavation Yield.
 */
public final class GigaDrillBreaker extends GatheringAbility {

    public GigaDrillBreaker() {
        super("giga_drill_breaker", Skill.EXCAVATION, ItemTags.SHOVELS, BlockTags.MINEABLE_WITH_SHOVEL);
    }

    /** Treasure Find while active: +100 doubles every tier's chance. */
    public static double treasureFind() {
        return Config.get().abilities.gigaDrillTreasureFind;
    }
}
