package com.camperscrub.skillcraft.skill.excavation;

import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.network.DowsingPayload;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.skill.mining.OreSenseScan;
import com.camperscrub.skillcraft.tree.TreeService;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BrushableBlock;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Excavation's level 250 capstone: while the player holds a shovel, suspicious sand and suspicious
 * gravel (any brushable block, so modded ones too) within 16 blocks are outlined through walls,
 * like Ore Sense. The server finds them and rescans once a second; the client only draws them.
 */
public final class Dowsing {

    public static int radius() {
        return Config.get().excavation.dowsingRadius;
    }

    public static final int MAX_BLOCKS = 100;
    private static final int REFRESH_TICKS = 20;

    private final TreeService trees;
    private final Set<UUID> showing = new HashSet<>(); // server thread only

    public Dowsing(TreeService trees) {
        this.trees = trees;
    }

    public void register() {
        // Registered in common code, so both sides know the payload.
        PayloadTypeRegistry.clientboundPlay().register(DowsingPayload.TYPE, DowsingPayload.CODEC);
        ServerTickEvents.END_SERVER_TICK.register(this::tick);
    }

    private void tick(MinecraftServer server) {
        boolean refresh = server.getTickCount() % REFRESH_TICKS == 0;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            UUID id = player.getUUID();
            boolean active = !player.isSpectator() && player.getMainHandItem().is(ItemTags.SHOVELS)
                    && trees.hasCapstone(player, Skill.EXCAVATION, ExcavationNodes.DOWSING);
            if (active) {
                // Scan straight away when the shovel comes out, then once a second.
                if (showing.add(id) || refresh) {
                    ServerPlayNetworking.send(player, new DowsingPayload(scan(player)));
                }
            } else if (showing.remove(id)) {
                ServerPlayNetworking.send(player, new DowsingPayload(List.of()));
            }
        }
    }

    private static List<BlockPos> scan(ServerPlayer player) {
        Level level = player.level();
        BlockPos centre = player.blockPosition();
        List<BlockPos> found = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(centre.offset(-radius(), -radius(), -radius()),
                centre.offset(radius(), radius(), radius()))) {
            if (pos.distSqr(centre) <= (double) radius() * radius()
                    && level.getBlockState(pos).getBlock() instanceof BrushableBlock) {
                found.add(pos.immutable());
            }
        }
        return OreSenseScan.nearest(centre, found, MAX_BLOCKS);
    }
}
