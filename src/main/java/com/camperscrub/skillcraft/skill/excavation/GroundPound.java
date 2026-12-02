package com.camperscrub.skillcraft.skill.excavation;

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
import net.minecraft.core.particles.BlockParticleOption;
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
 * Excavation's Ground Pound node (an either/or with Momentum). Press the active key (V) with a
 * shovel to dig out a crater where you're looking, up to 20 blocks away: 5 blocks in radius and 3
 * deep, from the block you look at downwards. Only blocks in {@code skillcraft:ground_poundable}
 * (dirt, sand, gravel, clay, soul sand) dig out, never ones a player placed or ones with contents.
 * Every block goes through the shared chain, so treasure, XP, Yield and shovel durability apply as
 * if dug by hand. 60 seconds between uses; a press that hits nothing costs no cooldown.
 */
public final class GroundPound implements KeyActive {

    public static int radius() {
        return Config.get().excavation.groundPoundRadius;
    }

    public static int depth() {
        return Config.get().excavation.groundPoundDepth;
    }

    public static double range() {
        return Config.get().excavation.groundPoundRange;
    }

    public static long cooldownTicks() {
        return KeyActiveInfo.GROUND_POUND.cooldownTicks();
    }

    private final TreeService trees;
    private final ChainBreaker chain;
    private final PlacedBlockTracker placedBlocks;
    private final ActionBar actionBar;
    private final Cooldowns<UUID> cooldowns = new Cooldowns<>();

    public GroundPound(TreeService trees, ChainBreaker chain, PlacedBlockTracker placedBlocks, ActionBar actionBar) {
        this.trees = trees;
        this.chain = chain;
        this.placedBlocks = placedBlocks;
        this.actionBar = actionBar;
    }

    @Override
    public KeyActiveInfo info() {
        return KeyActiveInfo.GROUND_POUND;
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
        return held.is(ItemTags.SHOVELS) && trees.rank(player, Skill.EXCAVATION, ExcavationNodes.GROUND_POUND) > 0;
    }

    @Override
    public void use(ServerPlayer player) {
        long now = player.level().getServer().getTickCount();
        long left = cooldowns.ticksLeft(player.getUUID(), now);
        if (left > 0) {
            Component name = Component.translatable(SkillTrees.EXCAVATION.translationKey(ExcavationNodes.GROUND_POUND));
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
        if (level.getBlockState(centre).canBeReplaced()) {
            centre = centre.below(); // looking at grass or snow on top: pound the ground under it
        }
        List<BlockPos> targets = new ArrayList<>();
        for (BlockPos pos : crater(centre, radius(), depth())) {
            BlockState state = level.getBlockState(pos);
            if (state.is(ExcavationTags.GROUND_POUNDABLE) && !state.hasBlockEntity()
                    && !placedBlocks.isPlaced(level, pos)) {
                targets.add(pos);
            }
        }
        if (targets.isEmpty()) {
            actionBar.show(player, Component.translatable("skillcraft.active.no_target").withStyle(ChatFormatting.GRAY));
            return;
        }
        cooldowns.start(player.getUUID(), now, cooldownTicks());
        slam(level, centre, level.getBlockState(centre));
        chain.breakAll(player, targets, held -> held.is(ItemTags.SHOVELS));
    }

    /** A heavy thud and a cloud of the ground's own dust. */
    private static void slam(ServerLevel level, BlockPos centre, BlockState ground) {
        Vec3 at = Vec3.atCenterOf(centre).add(0, 0.6, 0);
        if (!ground.isAir()) {
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), at.x, at.y, at.z,
                    120, radius() * 0.5, 0.3, radius() * 0.5, 0.2);
        }
        level.sendParticles(ParticleTypes.EXPLOSION, at.x, at.y, at.z, 3, 1.5, 0.2, 1.5, 0);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.MACE_SMASH_GROUND_HEAVY, SoundSource.PLAYERS, 1.0f, 0.8f);
    }

    /**
     * The crater's positions: a disc {@code radius} blocks across (slightly rounded) on the target's
     * layer and the {@code depth - 1} layers below it, top layer first and nearest first within
     * each layer. Pure logic.
     */
    public static List<BlockPos> crater(BlockPos centre, int radius, int depth) {
        double limit = (radius + 0.5) * (radius + 0.5);
        List<BlockPos> positions = new ArrayList<>();
        for (int dy = 0; dy > -depth; dy--) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (dx * dx + dz * dz <= limit) {
                        positions.add(centre.offset(dx, dy, dz));
                    }
                }
            }
        }
        positions.sort(Comparator.comparingInt((BlockPos pos) -> -pos.getY())
                .thenComparingDouble(pos -> pos.distSqr(centre)));
        return positions;
    }
}
