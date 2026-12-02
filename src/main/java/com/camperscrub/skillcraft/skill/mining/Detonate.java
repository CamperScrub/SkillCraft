package com.camperscrub.skillcraft.skill.mining;

import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.ability.AbilityTimings;
import com.camperscrub.skillcraft.data.PlacedBlockTracker;
import com.camperscrub.skillcraft.feedback.ActionBar;
import com.camperscrub.skillcraft.perk.ChainBreaker;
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
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * Mining's Detonate node (an either/or with Overdrive). Press the active key (V) with a pickaxe to
 * blow up a 4-block-radius ball where you're looking, up to 20 blocks away. Only blocks in
 * {@code skillcraft:detonatable} break, never ones a player placed or ones with contents, and the
 * blast hurts no one. Every block breaks through {@link ChainBreaker}, so it drops and gives XP as
 * if mined (it costs pickaxe durability too). 60 seconds between uses.
 */
public final class Detonate implements KeyActive {

    public static int radius() {
        return Config.get().mining.detonateRadius;
    }

    public static double range() {
        return Config.get().mining.detonateRange;
    }

    public static long cooldownTicks() {
        return KeyActiveInfo.DETONATE.cooldownTicks();
    }

    private final TreeService trees;
    private final ChainBreaker chain;
    private final PlacedBlockTracker placedBlocks;
    private final ActionBar actionBar;
    private final Cooldowns<UUID> cooldowns = new Cooldowns<>();

    public Detonate(TreeService trees, ChainBreaker chain, PlacedBlockTracker placedBlocks, ActionBar actionBar) {
        this.trees = trees;
        this.chain = chain;
        this.placedBlocks = placedBlocks;
        this.actionBar = actionBar;
    }

    @Override
    public KeyActiveInfo info() {
        return KeyActiveInfo.DETONATE;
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
        return held.is(ItemTags.PICKAXES) && trees.rank(player, Skill.MINING, MiningNodes.DETONATE) > 0;
    }

    @Override
    public void use(ServerPlayer player) {
        long now = player.level().getServer().getTickCount();
        Component name = Component.translatable(SkillTrees.MINING.translationKey(MiningNodes.DETONATE));
        long left = cooldowns.ticksLeft(player.getUUID(), now);
        if (left > 0) {
            long seconds = Math.ceilDiv(left, AbilityTimings.TICKS_PER_SECOND);
            actionBar.show(player, Component.translatable("skillcraft.ability.cooldown", name,
                    AbilityTimings.minutesAndSeconds(seconds)).withStyle(ChatFormatting.RED));
            return;
        }
        HitResult hit = player.pick(range(), 1.0f, false);
        if (!(hit instanceof BlockHitResult blockHit) || hit.getType() != HitResult.Type.BLOCK) {
            actionBar.show(player, Component.translatable("skillcraft.active.no_target").withStyle(ChatFormatting.GRAY));
            return;
        }
        ServerLevel level = player.level();
        BlockPos centre = blockHit.getBlockPos();
        List<BlockPos> targets = new ArrayList<>();
        for (BlockPos pos : ball(centre, radius())) {
            BlockState state = level.getBlockState(pos);
            if (state.is(MiningTags.DETONATABLE) && !state.hasBlockEntity() && !placedBlocks.isPlaced(level, pos)) {
                targets.add(pos);
            }
        }
        cooldowns.start(player.getUUID(), now, cooldownTicks());
        boom(level, centre);
        chain.breakAll(player, targets, held -> held.is(ItemTags.PICKAXES));
    }

    /** A big explosion's look and sound, without any of its damage. */
    private static void boom(ServerLevel level, BlockPos centre) {
        Vec3 at = Vec3.atCenterOf(centre);
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, at.x, at.y, at.z, 1, 0, 0, 0, 0);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y, at.z, 20, 1.5, 1.5, 1.5, 0.05);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.0f, 1.0f);
    }

    /**
     * Every position within {@code radius} of {@code centre} (a slightly rounded ball, so the
     * faces aren't single blocks), nearest first. Pure logic.
     */
    public static List<BlockPos> ball(BlockPos centre, int radius) {
        double limit = (radius + 0.5) * (radius + 0.5);
        List<BlockPos> positions = new ArrayList<>();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (dx * dx + dy * dy + dz * dz <= limit) {
                        positions.add(centre.offset(dx, dy, dz));
                    }
                }
            }
        }
        positions.sort(Comparator.comparingDouble(pos -> pos.distSqr(centre)));
        return positions;
    }
}
