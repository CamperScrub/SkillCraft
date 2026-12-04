package com.camperscrub.skillcraft.skill.herbalism;

import com.camperscrub.skillcraft.ability.AbilityYield;
import com.camperscrub.skillcraft.ability.SuperAbility;
import com.camperscrub.skillcraft.feedback.Numbers;
import com.camperscrub.skillcraft.skill.Skill;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Herbalism's super ability, readied with a hoe and started by harvesting a ripe crop, by
 * breaking it or with Reap. While active: bonus Herbalism Yield ({@link AbilityYield}), Broad
 * Strokes ({@link BroadStrokes}) and the growth pulse ({@link GrowthPulse}).
 */
public final class VerdantSurge implements SuperAbility {

    @Override
    public String id() {
        return "verdant_surge";
    }

    @Override
    public Skill skill() {
        return Skill.HERBALISM;
    }

    @Override
    public boolean isTool(ItemStack stack) {
        return stack.is(ItemTags.HOES);
    }

    @Override
    public boolean activatesOn(BlockState state) {
        return Crops.isRipeCrop(state);
    }

    @Override
    public Component improvement(int level) {
        return Component.translatable("skillcraft.ability.bonus_yield", Numbers.decimal(AbilityYield.yieldAtLevel(level)));
    }
}
