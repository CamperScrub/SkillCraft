package com.camperscrub.skillcraft.ability;

import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.feedback.Numbers;
import com.camperscrub.skillcraft.skill.Skill;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A gathering skill's super ability: readied with the skill's tool, started by breaking one of its
 * blocks, and while active those blocks break near-instantly. Its growing effect is bonus Yield
 * ({@link AbilityYield}, wired in the composition root). Super Breaker, Lumber Frenzy and Giga
 * Drill Breaker differ only in their id, skill, tool and blocks.
 */
public abstract class GatheringAbility implements SuperAbility {

    private final String id;
    private final Skill skill;
    private final TagKey<Item> tools;
    private final TagKey<Block> blocks;

    /**
     * @param tools  what readies it
     * @param blocks what starts it, and what breaks fast while it runs
     */
    protected GatheringAbility(String id, Skill skill, TagKey<Item> tools, TagKey<Block> blocks) {
        this.id = id;
        this.skill = skill;
        this.tools = tools;
        this.blocks = blocks;
    }

    /**
     * 45× break speed: stone, deepslate and ores break instantly even with a wooden pickaxe,
     * while obsidian with a diamond pickaxe still takes about a quarter of a second.
     */
    public static float speedMultiplier() {
        return (float) Config.get().abilities.speedMultiplier;
    }

    @Override
    public final String id() {
        return id;
    }

    @Override
    public final Skill skill() {
        return skill;
    }

    @Override
    public final boolean isTool(ItemStack stack) {
        return stack.is(tools);
    }

    @Override
    public final boolean activatesOn(BlockState state) {
        return state.is(blocks);
    }

    @Override
    public final float breakSpeedMultiplier(BlockState state) {
        return activatesOn(state) ? speedMultiplier() : 1;
    }

    /** The bonus Yield at {@code level}, for the "improved" message: "+10 Yield". */
    @Override
    public Component improvement(int level) {
        return Component.translatable("skillcraft.ability.bonus_yield", Numbers.decimal(AbilityYield.yieldAtLevel(level)));
    }
}
