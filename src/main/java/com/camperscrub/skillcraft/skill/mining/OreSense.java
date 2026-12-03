package com.camperscrub.skillcraft.skill.mining;

import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.ability.AbilityService;
import com.camperscrub.skillcraft.ability.SuperAbility;
import com.camperscrub.skillcraft.data.PlacedBlockTracker;
import com.camperscrub.skillcraft.network.OreSensePayload;
import com.camperscrub.skillcraft.perk.BlockHighlighter;
import com.camperscrub.skillcraft.world.BlockShapes;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.ToIntFunction;

/**
 * Super Breaker's Ore Sense: while the ability is active, natural ores within 12 blocks glow
 * through walls (further with the Deep Sense node). The scanning and sending is a
 * {@link BlockHighlighter}; this says when it's on and what counts as an ore.
 */
public final class OreSense {

    public static int radius() {
        return Config.get().abilities.oreSenseRadius;
    }

    public static final int MAX_ORES = 200;

    private final PlacedBlockTracker placedBlocks;
    private final ToIntFunction<ServerPlayer> extraRadius;
    private final BlockHighlighter highlighter;

    /** @param extraRadius blocks added to {@link #radius()} for a player (Deep Sense) */
    public OreSense(AbilityService abilities, SuperAbility superBreaker, PlacedBlockTracker placedBlocks,
                    BiConsumer<ServerPlayer, List<BlockPos>> send, ToIntFunction<ServerPlayer> extraRadius) {
        this.placedBlocks = placedBlocks;
        this.extraRadius = extraRadius;
        this.highlighter = new BlockHighlighter(player -> abilities.isActive(player, superBreaker), this::scan, send);
    }

    public void register() {
        // Registered in common code, so both sides know the payload.
        PayloadTypeRegistry.clientboundPlay().register(OreSensePayload.TYPE, OreSensePayload.CODEC);
        highlighter.register();
    }

    private List<BlockPos> scan(ServerPlayer player) {
        Level level = player.level();
        int radius = radius() + extraRadius.applyAsInt(player);
        return BlockShapes.sphereScan(player.blockPosition(), radius,
                pos -> level.getBlockState(pos).is(MiningTags.MINING_YIELD) && !placedBlocks.isPlaced(level, pos),
                MAX_ORES);
    }
}
