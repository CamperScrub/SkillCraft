package com.camperscrub.skillcraft.client;

import com.camperscrub.skillcraft.feedback.Fades;
import com.camperscrub.skillcraft.network.OreSensePayload;
import com.camperscrub.skillcraft.skill.mining.VeinOutline;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.util.ARGB;
import net.minecraft.util.Util;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Draws Ore Sense: the outline of each vein the server sent, through walls, in that ore's colour.
 * Ores of the same colour that touch form one vein, so only its outside edges are drawn. Each ore
 * fades in when it's first sensed and out when it leaves range or the ability ends.
 *
 * <p>Uses vanilla's gizmos (the same system as the debug outlines). Fabric's BEFORE_GIZMOS event
 * runs just before the frame's gizmos are gathered, so anything added there is drawn this frame.
 */
public final class OreSenseRenderer {

    /** If the server goes quiet for 3 seconds (lag, a missed message), fade everything out. */
    private static final long STALE_TICKS = 60;
    private static final long FADE_IN_MILLIS = 300;
    private static final long FADE_OUT_MILLIS = 500;
    private static final float LINE_WIDTH = 1.5f;
    private static final float MAX_ALPHA = 0.75f; // a little see-through, so veins don't overpower the view
    private static final int ALPHA_STEPS = 10;

    /** Ores of one colour at the same point in their fade are outlined together, as one shape. */
    private record Group(int colour, int step) {
    }

    private final Fades<BlockPos> fades = new Fades<>(FADE_IN_MILLIS, FADE_OUT_MILLIS);
    private long receivedAt;
    private boolean receiving;

    public void register() {
        // Handlers run on the client thread.
        ClientPlayNetworking.registerGlobalReceiver(OreSensePayload.TYPE, (payload, context) -> {
            fades.update(new HashSet<>(payload.ores()), Util.getMillis());
            receivedAt = context.client().level.getGameTime();
            receiving = !payload.ores().isEmpty();
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            fades.clear();
            receiving = false;
        });
        LevelRenderEvents.BEFORE_GIZMOS.register(context -> draw());
    }

    private void draw() {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        long now = Util.getMillis();
        if (receiving && level.getGameTime() - receivedAt > STALE_TICKS) {
            fades.update(Set.of(), now);
            receiving = false;
        }
        Map<BlockPos, Float> visible = fades.visible(now);
        if (visible.isEmpty()) {
            return;
        }

        // Group by colour and fade step, so diamonds next to iron still get two separate outlines.
        Map<Group, Set<BlockPos>> groups = new HashMap<>();
        visible.forEach((pos, alpha) -> {
            int colour = OreColours.colourOf(level.getBlockState(pos));
            if (colour != 0) { // 0: mined since the last scan
                Group group = new Group(colour, Math.round(alpha * ALPHA_STEPS));
                groups.computeIfAbsent(group, g -> new HashSet<>()).add(pos);
            }
        });
        groups.forEach((group, ores) -> {
            if (group.step() == 0) {
                return;
            }
            int colour = ARGB.multiplyAlpha(group.colour(), MAX_ALPHA * group.step() / ALPHA_STEPS);
            for (VeinOutline.Edge edge : VeinOutline.edges(ores)) {
                Gizmos.line(Vec3.atLowerCornerOf(edge.from()), Vec3.atLowerCornerOf(edge.to()), colour, LINE_WIDTH)
                        .setAlwaysOnTop();
            }
        });
    }
}
