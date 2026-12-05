package com.camperscrub.skillcraft.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

/**
 * SkillCraft's whole network protocol in one place. {@link #register} runs once in common code,
 * before anything registers a receiver, so the server and client always agree on every payload
 * type. Feature classes only register what they do when one arrives.
 */
public final class SkillCraftPayloads {

    private SkillCraftPayloads() {
    }

    public static void register() {
        // Client → server: key presses and the skill tree screen
        PayloadTypeRegistry.serverboundPlay().register(HelloPayload.TYPE, HelloPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ReadyAbilityPayload.TYPE, ReadyAbilityPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(UseActivePayload.TYPE, UseActivePayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(UltimineStatePayload.TYPE, UltimineStatePayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(BuyNodesPayload.TYPE, BuyNodesPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(RespecPayload.TYPE, RespecPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(TogglePerkPayload.TYPE, TogglePerkPayload.CODEC);

        // Server → client: what the HUD, screens and outlines show
        PayloadTypeRegistry.clientboundPlay().register(ConfigPayload.TYPE, ConfigPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(AbilityStatusPayload.TYPE, AbilityStatusPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ActiveCooldownPayload.TYPE, ActiveCooldownPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(OreSensePayload.TYPE, OreSensePayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(DowsingPayload.TYPE, DowsingPayload.CODEC);
    }

    /**
     * Sends {@code payload} to the player if their client has SkillCraft. Every server → client
     * message goes through here, so a player without the mod (or before their client has said
     * which channels it knows) is simply skipped.
     */
    public static void send(ServerPlayer player, CustomPacketPayload payload) {
        if (ServerPlayNetworking.canSend(player, payload.type())) {
            ServerPlayNetworking.send(player, payload);
        }
    }
}
