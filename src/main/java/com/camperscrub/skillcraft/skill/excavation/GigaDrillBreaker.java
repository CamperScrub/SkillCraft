package com.camperscrub.skillcraft.skill.excavation;

import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.ability.SuperAbility;
import com.camperscrub.skillcraft.skill.Skill;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Excavation's super ability, readied with a shovel. While active: near-instant digging of
 * anything a shovel is the right tool for (here), +100 Treasure Find so every treasure tier's
 * chance is doubled, and bonus Excavation Yield ({@code AbilityYield}). The last two are wired
 * in SkillCraft.
 */
public final class GigaDrillBreaker implements SuperAbility {

    /** 45× digging speed, the same as the other gathering abilities. */
    private static float speedMultiplier() {
        return (float) Config.get().abilities.speedMultiplier;
    }

    /** Treasure Find while active: +100 doubles every tier's chance. */
    public static double treasureFind() {
        return Config.get().abilities.gigaDrillTreasureFind;
    }

    @Override
    public String id() {
        return "giga_drill_breaker";
    }

    @Override
    public Skill skill() {
        return Skill.EXCAVATION;
    }

    @Override
    public boolean isTool(ItemStack stack) {
        return stack.is(ItemTags.SHOVELS);
    }

    @Override
    public boolean activatesOn(BlockState state) {
        return state.is(BlockTags.MINEABLE_WITH_SHOVEL);
    }

    @Override
    public float breakSpeedMultiplier(BlockState state) {
        return activatesOn(state) ? speedMultiplier() : 1;
    }

    @Override
    public void start(ServerPlayer player, int level) {
    }

    @Override
    public void end(ServerPlayer player) {
    }
}