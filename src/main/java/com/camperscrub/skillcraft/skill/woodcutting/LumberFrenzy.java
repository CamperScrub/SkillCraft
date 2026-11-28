package com.camperscrub.skillcraft.skill.woodcutting;

import com.camperscrub.skillcraft.ability.SuperAbility;
import com.camperscrub.skillcraft.skill.Skill;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Woodcutting's super ability. While active: near-instant chopping of logs (here), bonus
 * Woodcutting Yield ({@code AbilityYield}) and XP orbs from logs ({@code LumberFrenzyOrbs}), both
 * wired in SkillCraft.
 *
 * <p>EXERCISE. Fill in each method, using {@code SuperBreaker} as your guide. The differences:
 * <ul>
 *   <li>the id is "lumber_frenzy" and the skill is WOODCUTTING;</li>
 *   <li>axes ready it ({@code ItemTags.AXES});</li>
 *   <li>it activates on, and only speeds up, the Woodcutting Yield blocks
 *       ({@code WoodcuttingTags.WOODCUTTING_YIELD}), not everything an axe can mine.</li>
 * </ul>
 * {@code start} and {@code end} stay empty, like Super Breaker's.
 */
public final class LumberFrenzy implements SuperAbility {

    /** 45× chopping speed, the same as Super Breaker. */
    private static final float SPEED_MULTIPLIER = 45;

    @Override
    public String id() {
        return "lumber_frenzy";
    }

    @Override
    public Skill skill() {
        return Skill.MINING;
    }

    @Override
    public boolean isTool(ItemStack stack) {
        return stack.is(ItemTags.AXES);
    }

    @Override
    public boolean activatesOn(BlockState state) {
        return state.is(BlockTags.MINEABLE_WITH_AXE);
    }

    @Override
    public float breakSpeedMultiplier(BlockState state) {
        return activatesOn(state) ? SPEED_MULTIPLIER : 1;
    }

    @Override
    public void start(ServerPlayer player, int level) {
    }

    @Override
    public void end(ServerPlayer player) {
    }
}