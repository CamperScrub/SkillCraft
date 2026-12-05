package com.camperscrub.skillcraft.skill.mining;

import com.camperscrub.skillcraft.network.UltimineStatePayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Who is holding the Ultimine key, with which shape and facing, as their clients report it. Server thread only. */
public final class UltimineSelections {

    /** What a player holding the key has chosen. */
    public record Selection(UltimineShape shape, Direction face) {
    }

    private final Map<UUID, Selection> holding = new HashMap<>();

    public void register() {
        ServerPlayNetworking.registerGlobalReceiver(UltimineStatePayload.TYPE, (payload, context) -> {
            UUID id = context.player().getUUID();
            if (payload.held()) {
                holding.put(id, new Selection(UltimineShape.byIndex(payload.shape()),
                        Direction.from3DDataValue(Math.floorMod(payload.face(), 6))));
            } else {
                holding.remove(id);
            }
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> holding.remove(handler.getPlayer().getUUID()));
    }

    /** The player's selection, or empty if they aren't holding the key. */
    public Optional<Selection> of(ServerPlayer player) {
        return Optional.ofNullable(holding.get(player.getUUID()));
    }
}
