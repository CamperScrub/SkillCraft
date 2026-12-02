package com.camperscrub.skillcraft.perk;

import com.camperscrub.skillcraft.network.ActiveCooldownPayload;
import com.camperscrub.skillcraft.network.UseActivePayload;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Receives the active key and runs the {@link KeyActive} for the held tool, if the player has one.
 * Afterwards, and when a player joins, it tells their client how long each cooldown has left, so
 * the HUD can show it.
 */
public final class KeyActiveService {

    private final List<KeyActive> actives;

    public KeyActiveService(List<KeyActive> actives) {
        this.actives = List.copyOf(actives);
    }

    public void register() {
        // Registered in common code, so both sides know the payloads.
        PayloadTypeRegistry.serverboundPlay().register(UseActivePayload.TYPE, UseActivePayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ActiveCooldownPayload.TYPE, ActiveCooldownPayload.CODEC);
        // Fabric runs play payload handlers on the server thread.
        ServerPlayNetworking.registerGlobalReceiver(UseActivePayload.TYPE, (payload, context) -> use(context.player()));
        // A rejoining player's cooldowns are restored first (SavedCooldowns), so show what's left.
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            for (KeyActive active : actives) {
                sendCooldown(handler.getPlayer(), active);
            }
        });
    }

    private void use(ServerPlayer player) {
        if (player.isSpectator()) {
            return;
        }
        ItemStack held = player.getMainHandItem();
        for (KeyActive active : actives) {
            if (active.usableWith(player, held)) {
                active.use(player);
                sendCooldown(player, active);
                return;
            }
        }
    }

    private static void sendCooldown(ServerPlayer player, KeyActive active) {
        long now = player.level().getServer().getTickCount();
        long left = active.cooldownTicksLeft(player, now);
        if (left > 0 && ServerPlayNetworking.canSend(player, ActiveCooldownPayload.TYPE)) {
            ServerPlayNetworking.send(player, new ActiveCooldownPayload(active.info().key(), (int) left,
                    (int) active.info().cooldownTicks()));
        }
    }
}
