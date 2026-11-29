package com.camperscrub.skillcraft.skill.swordsmanship;

import com.camperscrub.skillcraft.ability.SuperAbility;
import com.camperscrub.skillcraft.feedback.Numbers;
import com.camperscrub.skillcraft.skill.Skill;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Swordsmanship's super ability, readied with a sword and started by hitting a mob or player.
 * While active, every sword hit causes a bleed, and bleeds stack and grow with Hemorrhage. The
 * bleeding itself lives in {@code RuptureHandler}, which checks whether this is active.
 */
public final class SerratedStrikes implements SuperAbility {

    @Override
    public String id() {
        return "serrated_strikes";
    }

    @Override
    public Skill skill() {
        return Skill.SWORDSMANSHIP;
    }

    @Override
    public boolean isTool(ItemStack stack) {
        return stack.is(ItemTags.SWORDS);
    }

    /** Swords don't start it by breaking blocks. */
    @Override
    public boolean activatesOn(BlockState state) {
        return false;
    }

    /** Mobs and players start it; armour stands and mannequins don't. */
    @Override
    public boolean activatesOnAttack(Entity target) {
        return target instanceof Mob || target instanceof Player;
    }

    /** "✦ Serrated Strikes improved: +12.5% bleed damage". */
    @Override
    public Component improvement(int level) {
        return Component.translatable("skillcraft.ability.hemorrhage", Numbers.percent(Hemorrhage.bonusDamage(level)));
    }

    @Override
    public void start(ServerPlayer player, int level) {
    }

    @Override
    public void end(ServerPlayer player) {
    }
}