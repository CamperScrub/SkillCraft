package com.camperscrub.skillcraft.skill.woodcutting;

import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.tree.TreeService;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Woodcutting's Green Thumb node: saplings within 8 blocks of the player grow 25% faster per rank.
 * Once a second, each sapling nearby gets a bonus random tick with the chance that adds that much
 * on top of the random ticks vanilla gives it (at the default random tick speed of 3).
 */
public final class GreenThumb {

    public static int radius() {
        return Config.get().woodcutting.greenThumbRadius;
    }

    public static double fasterPerRank() {
        return Config.get().woodcutting.greenThumbFasterPerRank;
    }

    private static final int EVERY_TICKS = 20;
    /** Vanilla's chance per game tick that a given block gets a random tick, at random tick speed 3. */
    private static final double VANILLA_TICK_CHANCE = 3.0 / 4096.0;

    private final TreeService trees;

    public GreenThumb(TreeService trees) {
        this.trees = trees;
    }

    public void register() {
        ServerTickEvents.END_SERVER_TICK.register(this::tick);
    }

    /** The chance each sapling gets a bonus random tick in one check, at a rank. Pure logic. */
    public static double bonusChance(int rank) {
        return rank * fasterPerRank() * VANILLA_TICK_CHANCE * EVERY_TICKS;
    }

    private void tick(MinecraftServer server) {
        if (server.getTickCount() % EVERY_TICKS != 0) {
            return;
        }
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (player.isSpectator()) {
                continue;
            }
            int rank = trees.rank(player, Skill.WOODCUTTING, WoodcuttingNodes.GREEN_THUMB);
            if (rank > 0) {
                boost(player.level(), player.blockPosition(), bonusChance(rank));
            }
        }
    }

    private static void boost(ServerLevel level, BlockPos centre, double chance) {
        RandomSource random = level.getRandom();
        for (BlockPos pos : BlockPos.betweenClosed(centre.offset(-radius(), -radius(), -radius()),
                centre.offset(radius(), radius(), radius()))) {
            if (!level.isLoaded(pos)) {
                continue;
            }
            BlockState state = level.getBlockState(pos);
            if (state.is(BlockTags.SAPLINGS) && state.isRandomlyTicking() && random.nextDouble() < chance) {
                state.randomTick(level, pos.immutable(), random);
            }
        }
    }
}
