package com.camperscrub.skillcraft.skill.mining;

import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.tree.TreeService;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.item.ItemEntity;

/**
 * Mining's Magnetism node (an either/or with Smelter's Touch): while holding a pickaxe, item drops
 * within 6 blocks are pulled to the player and picked up. Items someone threw (including the player
 * themselves) are left alone, so dropping something with Q still works.
 */
public final class Magnetism {

    public static double radius() {
        return Config.get().mining.magnetismRadius;
    }

    private static final int EVERY_TICKS = 2;

    private final TreeService trees;

    public Magnetism(TreeService trees) {
        this.trees = trees;
    }

    public void register() {
        ServerTickEvents.END_SERVER_TICK.register(this::tick);
    }

    private void tick(MinecraftServer server) {
        if (server.getTickCount() % EVERY_TICKS != 0) {
            return;
        }
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (player.isSpectator() || !player.isAlive() || !player.getMainHandItem().is(ItemTags.PICKAXES)
                    || trees.rank(player, Skill.MINING, MiningNodes.MAGNETISM) == 0) {
                continue;
            }
            for (ItemEntity item : player.level().getEntitiesOfClass(ItemEntity.class,
                    player.getBoundingBox().inflate(radius()),
                    item -> item.isAlive() && item.getOwner() == null && item.distanceToSqr(player) <= radius() * radius())) {
                item.teleportTo(player.getX(), player.getY(), player.getZ());
                item.setNoPickUpDelay(); // vanilla picks it up next tick, with the usual sound
            }
        }
    }
}
