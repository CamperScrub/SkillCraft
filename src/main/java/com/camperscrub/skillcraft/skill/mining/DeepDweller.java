package com.camperscrub.skillcraft.skill.mining;

import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.ability.AbilityService;
import com.camperscrub.skillcraft.ability.SuperAbility;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.tree.TreeService;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/**
 * Mining's Deep Dweller node: below Y 0, Super Breaker's cooldown runs 1.25× as fast. Every 4
 * ticks spent down there takes one extra tick off it; the client is told once a second so the HUD
 * stays in step.
 */
public final class DeepDweller {

    /** One extra tick every 4: 1.25× speed. */
    public static int everyTicks() {
        return Config.get().mining.deepDwellerEveryTicks;
    }

    public static double belowY() {
        return Config.get().mining.deepDwellerBelowY;
    }

    private static final int RESYNC_TICKS = 20;

    private final AbilityService abilities;
    private final SuperAbility superBreaker;
    private final TreeService trees;

    public DeepDweller(AbilityService abilities, SuperAbility superBreaker, TreeService trees) {
        this.abilities = abilities;
        this.superBreaker = superBreaker;
        this.trees = trees;
    }

    public void register() {
        ServerTickEvents.END_SERVER_TICK.register(this::tick);
    }

    private void tick(MinecraftServer server) {
        int tick = server.getTickCount();
        if (tick % everyTicks() != 0) {
            return;
        }
        boolean resync = tick % RESYNC_TICKS == 0;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (player.getY() < belowY() && trees.rank(player, Skill.MINING, MiningNodes.DEEP_DWELLER) > 0) {
                abilities.shortenCooldown(player, superBreaker, 1, resync);
            }
        }
    }
}
