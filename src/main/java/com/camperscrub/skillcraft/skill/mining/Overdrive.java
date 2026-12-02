package com.camperscrub.skillcraft.skill.mining;

import com.camperscrub.skillcraft.ability.AbilityService;
import com.camperscrub.skillcraft.ability.SuperAbility;
import com.camperscrub.skillcraft.data.PlacedBlockTracker;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.tree.TreeService;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Mining's Overdrive node (an either/or with Detonate): each natural ore mined during Super Breaker
 * adds half a second to it, up to 10 extra seconds per activation. Vein Miner ores count too.
 */
public final class Overdrive {

    public static final long TICKS_PER_ORE = 10;
    public static final long MAX_EXTRA_TICKS = 200;

    /** How much one activation has been extended so far. */
    private record Extension(long activatedAt, long added) {
    }

    private final AbilityService abilities;
    private final SuperAbility superBreaker;
    private final TreeService trees;
    private final PlacedBlockTracker placedBlocks;
    private final Map<UUID, Extension> extensions = new HashMap<>(); // server thread only

    public Overdrive(AbilityService abilities, SuperAbility superBreaker, TreeService trees,
                     PlacedBlockTracker placedBlocks) {
        this.abilities = abilities;
        this.superBreaker = superBreaker;
        this.trees = trees;
        this.placedBlocks = placedBlocks;
    }

    public void register() {
        PlayerBlockBreakEvents.AFTER.register(this::onBlockBroken);
    }

    private void onBlockBroken(Level level, Player player, BlockPos pos, BlockState state, BlockEntity blockEntity) {
        if (!(player instanceof ServerPlayer serverPlayer) || !state.is(MiningTags.MINING_YIELD)
                || placedBlocks.isPlaced(level, pos)
                || trees.rank(serverPlayer, Skill.MINING, MiningNodes.OVERDRIVE) == 0) {
            return;
        }
        long activatedAt = abilities.activeSince(serverPlayer, superBreaker);
        if (activatedAt < 0) {
            return; // Super Breaker isn't running
        }
        Extension extension = extensions.get(serverPlayer.getUUID());
        long added = extension != null && extension.activatedAt() == activatedAt ? extension.added() : 0;
        long ticks = ticksToAdd(added);
        if (ticks > 0 && abilities.extendActive(serverPlayer, superBreaker, ticks)) {
            extensions.put(serverPlayer.getUUID(), new Extension(activatedAt, added + ticks));
        }
    }

    /** Ticks one more ore adds when {@code alreadyAdded} have been added this activation. Pure logic. */
    public static long ticksToAdd(long alreadyAdded) {
        return Math.max(0, Math.min(TICKS_PER_ORE, MAX_EXTRA_TICKS - alreadyAdded));
    }
}
