package com.camperscrub.skillcraft.skill.herbalism;

import com.camperscrub.skillcraft.ability.AbilityService;
import com.camperscrub.skillcraft.ability.SuperAbility;
import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.tree.TreeService;
import com.camperscrub.skillcraft.util.Players;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Verdant Surge's growth pulse: once a second while it's active, a 20% chance (always, with Steady
 * Pulse) that every crop within 3 blocks of the player grows one stage. Sunlit Surge reaches
 * further. Crops that are already fully grown are left alone.
 */
public final class GrowthPulse {

    private final AbilityService abilities;
    private final SuperAbility surge;
    private final TreeService trees;

    public GrowthPulse(AbilityService abilities, SuperAbility surge, TreeService trees) {
        this.abilities = abilities;
        this.surge = surge;
        this.trees = trees;
    }

    public void register() {
        ServerTickEvents.END_SERVER_TICK.register(this::tick);
    }

    /** The chance a pulse goes off: 1 with Steady Pulse, else the configured chance. Pure logic. */
    public static double chance(boolean steady) {
        return steady ? 1 : Config.get().herbalism.growthPulseChance;
    }

    private void tick(MinecraftServer server) {
        if (server.getTickCount() % Config.get().herbalism.growthPulseEveryTicks != 0) {
            return;
        }
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (player.isSpectator() || Players.isFake(player) || !abilities.isActive(player, surge)) {
                continue;
            }
            double chance = chance(trees.hasCapstone(player, HerbalismNodes.STEADY_PULSE));
            if (chance >= 1 || player.getRandom().nextDouble() < chance) {
                pulse(player, HerbalismNodes.pulseRadius(trees.rank(player, HerbalismNodes.SUNLIT_SURGE)));
            }
        }
    }

    private static void pulse(ServerPlayer player, int radius) {
        ServerLevel level = player.level();
        BlockPos centre = player.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(centre.offset(-radius, -radius, -radius),
                centre.offset(radius, radius, radius))) {
            if (!level.isLoaded(pos)) {
                continue;
            }
            BlockState state = level.getBlockState(pos);
            if (Crops.isCrop(state) && !Crops.isFullyGrown(state)) {
                level.setBlock(pos, Crops.withAge(state, Crops.age(state) + 1), Block.UPDATE_CLIENTS);
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 0.4,
                        pos.getZ() + 0.5, 2, 0.25, 0.15, 0.25, 0);
            }
        }
    }
}
