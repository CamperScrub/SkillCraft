package com.camperscrub.skillcraft.config;

import com.camperscrub.skillcraft.network.ConfigPayload;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/** Loads the config when the server starts, and keeps every player's copy the same as the server's. */
public final class ConfigSync {

    private ConfigSync() {
    }

    public static void register() {
        PayloadTypeRegistry.clientboundPlay().register(ConfigPayload.TYPE, ConfigPayload.CODEC);
        ServerLifecycleEvents.SERVER_STARTING.register(server -> Config.load());
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> send(handler.getPlayer()));
    }

    /** Reloads the file and sends it to everyone. Returns null if it loaded, otherwise the problem. */
    public static String reload(MinecraftServer server) {
        String problem = Config.load();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            send(player);
        }
        return problem;
    }

    private static void send(ServerPlayer player) {
        if (ServerPlayNetworking.canSend(player, ConfigPayload.TYPE)) {
            ServerPlayNetworking.send(player, new ConfigPayload(Config.toJson(Config.get())));
        }
    }
}
