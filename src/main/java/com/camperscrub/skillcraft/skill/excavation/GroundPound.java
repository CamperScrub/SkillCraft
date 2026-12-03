package com.camperscrub.skillcraft.skill.excavation;

import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.data.PlacedBlockTracker;
import com.camperscrub.skillcraft.feedback.ActionBar;
import com.camperscrub.skillcraft.perk.ChainBreaker;
import com.camperscrub.skillcraft.perk.CooldownKeyActive;
import com.camperscrub.skillcraft.perk.KeyActiveInfo;
import com.camperscrub.skillcraft.tree.TreeService;
import com.camperscrub.skillcraft.world.BlockShapes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;

/**
 * Excavation's Ground Pound node (an either/or with Momentum). Press the active key (V) with a
 * shovel to dig out a crater where you're looking, up to 20 blocks away: 5 blocks in radius and 3
 * deep, from the block you look at downwards. Only blocks in {@code skillcraft:ground_poundable}
 * (dirt, sand, gravel, clay, soul sand) dig out, never ones a player placed or ones with contents.
 * Every block goes through the shared chain, so treasure, XP, Yield and shovel durability apply as
 * if dug by hand. 60 seconds between uses; a press that hits nothing costs no cooldown.
 */
public final class GroundPound extends CooldownKeyActive {

    public static int radius() {
        return Config.get().excavation.groundPoundWidth;
    }

    public static int depth() {
        return Config.get().excavation.groundPoundDepth;
    }

    public static double range() {
        return Config.get().excavation.groundPoundRange;
    }

    private final ChainBreaker chain;
    private final PlacedBlockTracker placedBlocks;

    public GroundPound(TreeService trees, ChainBreaker chain, PlacedBlockTracker placedBlocks, ActionBar actionBar) {
        super(KeyActiveInfo.GROUND_POUND, trees, actionBar);
        this.chain = chain;
        this.placedBlocks = placedBlocks;
    }

    @Override
    protected boolean fire(ServerPlayer player) {
        Optional<BlockPos> target = BlockShapes.lookedAt(player, range());
        if (target.isEmpty()) {
            noTarget(player);
            return false;
        }
        ServerLevel level = player.level();
        BlockPos centre = target.get();
        if (level.getBlockState(centre).canBeReplaced()) {
            centre = centre.below(); // looking at grass or snow on top: pound the ground under it
        }
        List<BlockPos> targets = ChainBreaker.breakable(level, BlockShapes.crater(centre, radius(), depth()),
                ExcavationTags.GROUND_POUNDABLE, placedBlocks);
        if (targets.isEmpty()) {
            noTarget(player);
            return false;
        }
        slam(level, centre, level.getBlockState(centre));
        chain.breakAll(player, targets, held -> held.is(ItemTags.SHOVELS));
        return true;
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
}
