package com.camperscrub.skillcraft.skill.woodcutting;

import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.ability.SuperAbility;
import com.camperscrub.skillcraft.skill.Skill;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Woodcutting's super ability, readied with an axe. While active: near-instant chopping of
 * Woodcutting Yield blocks (here), bonus Woodcutting Yield ({@code AbilityYield}) and XP orbs
 * from logs ({@code LumberFrenzyOrbs}), both wired in SkillCraft. Works like
 * {@code SuperBreaker}, but only speeds up logs, not everything an axe can mine.
 */
public final class LumberFrenzy implements SuperAbility {

    /** 45× chopping speed, the same as Super Breaker. */
    private static float speedMultiplier() {
        return (float) Config.get().abilities.speedMultiplier;
    }

    @Override
    public String id() {
        return "lumber_frenzy";
    }

    @Override
    public Skill skill() {
        return Skill.WOODCUTTING;
    }

    @Override
    public boolean isTool(ItemStack stack) {
        return stack.is(ItemTags.AXES);
    }

    @Override
    public boolean activatesOn(BlockState state) {
        return state.is(WoodcuttingTags.WOODCUTTING_YIELD);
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