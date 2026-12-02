package com.camperscrub.skillcraft.skill.mining;

import com.camperscrub.skillcraft.network.VeinMinerKeyPayload;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** Which players are holding the Vein Miner key right now, as their clients report it. Server thread only. */
public final class VeinMinerKeys {

    private final Set<UUID> holding = new HashSet<>();

    public void register() {
        // Registered in common code, so both sides know the payload.
        PayloadTypeRegistry.serverboundPlay().register(VeinMinerKeyPayload.TYPE, VeinMinerKeyPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(VeinMinerKeyPayload.TYPE, (payload, context) -> {
            UUID id = context.player().getUUID();
            if (payload.held()) {
                holding.add(id);
            } else {
                holding.remove(id);
            }
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> holding.remove(handler.getPlayer().getUUID()));
    }

    public boolean isHeld(ServerPlayer player) {
        return holding.contains(player.getUUID());
    }
}
