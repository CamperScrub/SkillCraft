package com.camperscrub.skillcraft.skill.woodcutting;

import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.ability.AbilityTimings;
import com.camperscrub.skillcraft.data.PlacedBlockTracker;
import com.camperscrub.skillcraft.feedback.ActionBar;
import com.camperscrub.skillcraft.perk.Cooldowns;
import com.camperscrub.skillcraft.perk.KeyActive;
import com.camperscrub.skillcraft.perk.KeyActiveInfo;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.tree.SkillTrees;
import com.camperscrub.skillcraft.tree.TreeService;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

/**
 * Woodcutting's Hurl node (an either/or with Momentum). Press the active key (V) with an axe to
 * throw it up to 20 blocks. It flies through leaves and anything you could walk through, and fells
 * the first natural tree it reaches with Sweep, so every Woodcutting effect applies (it works while
 * sneaking too). Then it comes back. 30 seconds between throws; a throw that hits nothing costs no
 * cooldown.
 */
public final class Hurl implements KeyActive {

    public static double range() {
        return Config.get().woodcutting.hurlRange;
    }

    public static long cooldownTicks() {
        return KeyActiveInfo.HURL.cooldownTicks();
    }

    private static final double STEP = 0.25;

    private final TreeService trees;
    private final SweepHandler sweep;
    private final PlacedBlockTracker placedBlocks;
    private final ActionBar actionBar;
    private final Cooldowns<UUID> cooldowns = new Cooldowns<>();

    public Hurl(TreeService trees, SweepHandler sweep, PlacedBlockTracker placedBlocks, ActionBar actionBar) {
        this.trees = trees;
        this.sweep = sweep;
        this.placedBlocks = placedBlocks;
        this.actionBar = actionBar;
    }

    @Override
    public KeyActiveInfo info() {
        return KeyActiveInfo.HURL;
    }

    @Override
    public long cooldownTicksLeft(ServerPlayer player, long now) {
        return cooldowns.ticksLeft(player.getUUID(), now);
    }

    @Override
    public void restoreCooldown(ServerPlayer player, long now, long ticks) {
        cooldowns.start(player.getUUID(), now, ticks);
    }

    @Override
    public void forget(ServerPlayer player) {
        cooldowns.forget(player.getUUID());
    }

    @Override
    public boolean usableWith(ServerPlayer player, ItemStack held) {
        return held.is(ItemTags.AXES) && trees.rank(player, Skill.WOODCUTTING, WoodcuttingNodes.HURL) > 0;
    }

    @Override
    public void use(ServerPlayer player) {
        long now = player.level().getServer().getTickCount();
        long left = cooldowns.ticksLeft(player.getUUID(), now);
        if (left > 0) {
            Component name = Component.translatable(SkillTrees.WOODCUTTING.translationKey(WoodcuttingNodes.HURL));
            long seconds = Math.ceilDiv(left, AbilityTimings.TICKS_PER_SECOND);
            actionBar.show(player, Component.translatable("skillcraft.ability.cooldown", name,
                    AbilityTimings.minutesAndSeconds(seconds)).withStyle(ChatFormatting.RED));
            return;
        }
        ServerLevel level = player.level();
        Vec3 from = player.getEyePosition();
        BlockPos target = firstLog(level, from, player.getLookAngle());
        if (target == null) {
            actionBar.show(player, Component.translatable("skillcraft.active.no_target").withStyle(ChatFormatting.GRAY));
            return;
        }
        cooldowns.start(player.getUUID(), now, cooldownTicks());
        trail(level, from, Vec3.atCenterOf(target));
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.TRIDENT_THROW,
                SoundSource.PLAYERS, 1.0f, 0.8f);
        sweep.chopFrom(player, target);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.TRIDENT_RETURN,
                SoundSource.PLAYERS, 1.0f, 1.0f);
    }

    /**
     * The first natural log along the throw, or null if something solid is in the way first or
     * nothing is in range. Leaves and blocks without collision don't stop it.
     */
    private BlockPos firstLog(ServerLevel level, Vec3 from, Vec3 direction) {
        BlockPos last = null;
        for (double distance = 0; distance <= range(); distance += STEP) {
            BlockPos pos = BlockPos.containing(from.add(direction.scale(distance)));
            if (pos.equals(last)) {
                continue;
            }
            last = pos;
            BlockState state = level.getBlockState(pos);
            if (state.is(WoodcuttingTags.WOODCUTTING_YIELD)) {
                return placedBlocks.isPlaced(level, pos) ? null : pos;
            }
            if (!state.is(BlockTags.LEAVES) && !state.getCollisionShape(level, pos).isEmpty()) {
                return null; // hit something solid first
            }
        }
        return null;
    }

    private static void trail(ServerLevel level, Vec3 from, Vec3 to) {
        Vec3 step = to.subtract(from);
        int points = (int) Math.ceil(step.length() * 2);
        for (int i = 1; i <= points; i++) {
            Vec3 at = from.add(step.scale((double) i / points));
            level.sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 1, 0, 0, 0, 0);
        }
        level.sendParticles(ParticleTypes.SWEEP_ATTACK, to.x, to.y, to.z, 1, 0, 0, 0, 0);
    }
}
