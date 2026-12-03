package com.camperscrub.skillcraft.perk;

import com.camperscrub.skillcraft.feedback.ActionBar;
import com.camperscrub.skillcraft.tree.SkillTrees;
import com.camperscrub.skillcraft.tree.TreeService;
import com.camperscrub.skillcraft.util.Ticks;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.UUID;

/**
 * What every key active shares: a per-player cooldown (saved across relogs by
 * {@code SavedCooldowns}), the "holding the right tool and owns the node" check from its
 * {@link KeyActiveInfo}, and the "on cooldown" and "nothing to hit" messages. Subclasses only say
 * what happens when it fires ({@link #fire}). Server thread only.
 */
public abstract class CooldownKeyActive implements KeyActive {

    private final KeyActiveInfo info;
    private final Cooldowns<UUID> cooldowns = new Cooldowns<>();
    protected final TreeService trees;
    protected final ActionBar actionBar;

    protected CooldownKeyActive(KeyActiveInfo info, TreeService trees, ActionBar actionBar) {
        this.info = info;
        this.trees = trees;
        this.actionBar = actionBar;
    }

    /**
     * Does the active's thing. Return false if there was nothing to do (no target in reach), so
     * the press costs no cooldown; true once it has fired.
     */
    protected abstract boolean fire(ServerPlayer player);

    @Override
    public final KeyActiveInfo info() {
        return info;
    }

    @Override
    public boolean usableWith(ServerPlayer player, ItemStack held) {
        return held.is(info.tools()) && trees.rank(player, info.skill(), info.node()) > 0;
    }

    @Override
    public final void use(ServerPlayer player) {
        long now = player.level().getServer().getTickCount();
        long left = cooldowns.ticksLeft(player.getUUID(), now);
        if (left > 0) {
            actionBar.show(player, Component.translatable("skillcraft.ability.cooldown", name(),
                    Ticks.countdown(left)).withStyle(ChatFormatting.RED));
            return;
        }
        if (fire(player)) {
            cooldowns.start(player.getUUID(), now, info.cooldownTicks());
        }
    }

    @Override
    public final long cooldownTicksLeft(ServerPlayer player, long now) {
        return cooldowns.ticksLeft(player.getUUID(), now);
    }

    @Override
    public final void restoreCooldown(ServerPlayer player, long now, long ticks) {
        cooldowns.start(player.getUUID(), now, ticks);
    }

    @Override
    public final void forget(ServerPlayer player) {
        cooldowns.forget(player.getUUID());
    }

    /** Tells the player the press found nothing to act on. Call it before returning false from {@link #fire}. */
    protected final void noTarget(ServerPlayer player) {
        actionBar.show(player, Component.translatable("skillcraft.active.no_target").withStyle(ChatFormatting.GRAY));
    }

    /** The node's display name, such as "Detonate". */
    protected final Component name() {
        return Component.translatable(SkillTrees.of(info.skill()).translationKey(info.node()));
    }
}
