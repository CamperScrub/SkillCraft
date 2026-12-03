package com.camperscrub.skillcraft.skill.mining;

import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.data.PlacedBlockTracker;
import com.camperscrub.skillcraft.feedback.ActionBar;
import com.camperscrub.skillcraft.perk.ChainBreaker;
import com.camperscrub.skillcraft.perk.CooldownKeyActive;
import com.camperscrub.skillcraft.perk.KeyActiveInfo;
import com.camperscrub.skillcraft.tree.TreeService;
import com.camperscrub.skillcraft.world.BlockShapes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;

/**
 * Mining's Detonate node (an either/or with Overdrive). Press the active key (V) with a pickaxe to
 * blow up a 4-block-radius ball where you're looking, up to 20 blocks away. Only blocks in
 * {@code skillcraft:detonatable} break, never ones a player placed or ones with contents, and the
 * blast hurts no one. Every block breaks through {@link ChainBreaker}, so it drops and gives XP as
 * if mined (it costs pickaxe durability too). 60 seconds between uses; a press that hits nothing
 * costs no cooldown.
 */
public final class Detonate extends CooldownKeyActive {

    public static int radius() {
        return Config.get().mining.detonateRadius;
    }

    public static double range() {
        return Config.get().mining.detonateRange;
    }

    private final ChainBreaker chain;
    private final PlacedBlockTracker placedBlocks;

    public Detonate(TreeService trees, ChainBreaker chain, PlacedBlockTracker placedBlocks, ActionBar actionBar) {
        super(KeyActiveInfo.DETONATE, trees, actionBar);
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
        List<BlockPos> targets = ChainBreaker.breakable(level, BlockShapes.ball(centre, radius()), MiningTags.DETONATABLE,
                placedBlocks);
        boom(level, centre);
        chain.breakAll(player, targets, held -> held.is(ItemTags.PICKAXES));
        return true;
    }

    /** A big explosion's look and sound, without any of its damage. */
    private static void boom(ServerLevel level, BlockPos centre) {
        Vec3 at = Vec3.atCenterOf(centre);
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, at.x, at.y, at.z, 1, 0, 0, 0, 0);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y, at.z, 20, 1.5, 1.5, 1.5, 0.05);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.0f, 1.0f);
    }
}
