package com.camperscrub.skillcraft.client;

import com.camperscrub.skillcraft.network.OreSensePayload;
import com.camperscrub.skillcraft.skill.mining.VeinOutline;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Draws Ore Sense: the outline of each vein the server sent, through walls, in that ore's colour.
 * Ores of the same colour that touch form one vein, so only its outside edges are drawn.
 *
 * <p>Uses vanilla's gizmos (the same system as the debug outlines). Fabric's BEFORE_GIZMOS event
 * runs just before the frame's gizmos are gathered, so anything added there is drawn this frame.
 */
public final class OreSenseRenderer {

    /** If the server goes quiet for 3 seconds (lag, a missed message), stop drawing. */
    private static final long STALE_TICKS = 60;
    private static final float LINE_WIDTH = 2.0f;

    private List<BlockPos> ores = List.of();
    private long receivedAt;

    public void register() {
        // Handlers run on the client thread.
        ClientPlayNetworking.registerGlobalReceiver(OreSensePayload.TYPE, (payload, context) -> {
            ores = payload.ores();
            receivedAt = context.client().level.getGameTime();
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ores = List.of());
        LevelRenderEvents.BEFORE_GIZMOS.register(context -> draw());
    }

    private void draw() {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || ores.isEmpty()) {
            return;
        }
        if (level.getGameTime() - receivedAt > STALE_TICKS) {
            ores = List.of();
            return;
        }
        // Group by colour, so diamonds next to iron still get two separate outlines.
        Map<Integer, Set<BlockPos>> byColour = new HashMap<>();
        for (BlockPos pos : ores) {
            int colour = OreColours.colourOf(level.getBlockState(pos));
            if (colour != 0) { // 0: mined since the last scan
                byColour.computeIfAbsent(colour, c -> new HashSet<>()).add(pos);
            }
        }
        byColour.forEach((colour, veins) -> {
            for (VeinOutline.Edge edge : VeinOutline.edges(veins)) {
                Gizmos.line(Vec3.atLowerCornerOf(edge.from()), Vec3.atLowerCornerOf(edge.to()), colour, LINE_WIDTH)
                        .setAlwaysOnTop();
            }
        });
    }
}