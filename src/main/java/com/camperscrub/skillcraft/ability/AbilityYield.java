package com.camperscrub.skillcraft.ability;

import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.xp.SkillLevels;
import com.camperscrub.skillcraft.yield.YieldSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The growing effect of a gathering ability: +5 Yield per step on the skill's Yield blocks, only
 * while the ability is active. Super Breaker, Lumber Frenzy and Giga Drill Breaker each have one.
 */
public final class AbilityYield implements YieldSource {

    public static double yieldPerStep() {
        return Config.get().abilities.yieldPerStep;
    }

    /** The bonus Yield while active at a skill level: {@link #yieldPerStep()} for every step. */
    public static double yieldAtLevel(int level) {
        return yieldPerStep() * AbilityTimings.steps(level);
    }

    private final SuperAbility ability;
    private final TagKey<Block> blocks;
    private final AbilityService abilities;
    private final SkillLevels levels;

    public AbilityYield(SuperAbility ability, TagKey<Block> blocks, AbilityService abilities, SkillLevels levels) {
        this.ability = ability;
        this.blocks = blocks;
        this.abilities = abilities;
        this.levels = levels;
    }

    @Override
    public double yieldFor(ServerPlayer player, BlockState state) {
        if (!state.is(blocks) || !abilities.isActive(player, ability)) {
            return 0;
        }
        return yieldAtLevel(levels.level(player, ability.skill()));
    }
}
