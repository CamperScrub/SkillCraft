package com.camperscrub.skillcraft.perk;

import com.camperscrub.skillcraft.network.UseActivePayload;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** Receives the active key and runs the {@link KeyActive} for the held tool, if the player has one. */
public final class KeyActiveService {

    private final List<KeyActive> actives;

    public KeyActiveService(List<KeyActive> actives) {
        this.actives = List.copyOf(actives);
    }

    public void register() {
        // Registered in common code, so both sides know the payload.
        PayloadTypeRegistry.serverboundPlay().register(UseActivePayload.TYPE, UseActivePayload.CODEC);
        // Fabric runs play payload handlers on the server thread.
        ServerPlayNetworking.registerGlobalReceiver(UseActivePayload.TYPE, (payload, context) -> use(context.player()));
    }

    private void use(ServerPlayer player) {
        if (player.isSpectator()) {
            return;
        }
        ItemStack held = player.getMainHandItem();
        for (KeyActive active : actives) {
            if (active.usableWith(player, held)) {
                active.use(player);
                return;
            }
        }
    }
}
