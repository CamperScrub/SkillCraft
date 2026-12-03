package com.camperscrub.skillcraft.perk;

import com.camperscrub.skillcraft.ability.AbilityService;
import com.camperscrub.skillcraft.ability.SuperAbility;
import com.camperscrub.skillcraft.data.PlacedBlockTracker;
import com.camperscrub.skillcraft.skill.NodeRef;
import com.camperscrub.skillcraft.tree.TreeService;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.LongSupplier;

/**
 * A tree node that makes a super ability last longer the more it's used: each natural block in
 * {@code blocks} broken while the ability runs adds some ticks, up to a cap per activation.
 * Mining's Overdrive and the Woodcutting and Excavation Momentums. Blocks broken by a chain
 * (Vein Miner, Sweep) count too. Swordsmanship's Bloodrush uses {@link #extend} for sword hits
 * instead of blocks.
 */
public final class AbilityExtender {

    /** How much one activation has been extended so far. */
    private record Extension(long activatedAt, long added) {
    }

    private final AbilityService abilities;
    private final SuperAbility ability;
    private final TreeService trees;
    private final NodeRef node;
    private final TagKey<Block> blocks;
    private final LongSupplier ticksPerBlock;
    private final LongSupplier maxTicks;
    private final PlacedBlockTracker placedBlocks;
    private final Map<UUID, Extension> extensions = new HashMap<>(); // server thread only

    public AbilityExtender(AbilityService abilities, SuperAbility ability, TreeService trees, NodeRef node,
                           TagKey<Block> blocks, LongSupplier ticksPerBlock, LongSupplier maxTicks, PlacedBlockTracker placedBlocks) {
        this.abilities = abilities;
        this.ability = ability;
        this.trees = trees;
        this.node = node.requireIn(ability.skill());
        this.blocks = blocks;
        this.ticksPerBlock = ticksPerBlock;
        this.maxTicks = maxTicks;
        this.placedBlocks = placedBlocks;
    }

    /** A version for perks that count something other than blocks: call {@link #extend} yourself. */
    public AbilityExtender(AbilityService abilities, SuperAbility ability, TreeService trees, NodeRef node,
                           LongSupplier ticksPerUse, LongSupplier maxTicks) {
        this(abilities, ability, trees, node, null, ticksPerUse, maxTicks, null);
    }

    /** Listens for broken blocks. Not needed for the version without blocks. */
    public void register() {
        if (blocks != null) {
            PlayerBlockBreakEvents.AFTER.register(this::onBlockBroken);
        }
    }

    private void onBlockBroken(Level level, Player player, BlockPos pos, BlockState state, BlockEntity blockEntity) {
        if (player instanceof ServerPlayer serverPlayer && state.is(blocks) && !placedBlocks.isPlaced(level, pos)) {
            extend(serverPlayer);
        }
    }

    /** One more use (a block, a hit): extends the ability if it's running and the player owns the node. */
    public void extend(ServerPlayer serverPlayer) {
        if (trees.rank(serverPlayer, node) == 0) {
            return;
        }
        long activatedAt = abilities.activeSince(serverPlayer, ability);
        if (activatedAt < 0) {
            return; // the ability isn't running
        }
        Extension extension = extensions.get(serverPlayer.getUUID());
        long added = extension != null && extension.activatedAt() == activatedAt ? extension.added() : 0;
        long ticks = ticksToAdd(added, ticksPerBlock.getAsLong(), maxTicks.getAsLong());
        if (ticks > 0 && abilities.extendActive(serverPlayer, ability, ticks)) {
            extensions.put(serverPlayer.getUUID(), new Extension(activatedAt, added + ticks));
        }
    }

    /**
     * Ticks one more block adds when {@code alreadyAdded} have been added this activation: a full
     * step until the cap, then whatever is left of it, then nothing. Pure logic.
     */
    public static long ticksToAdd(long alreadyAdded, long ticksPerBlock, long maxTicks) {
        return Math.max(0, Math.min(ticksPerBlock, maxTicks - alreadyAdded));
    }
}
