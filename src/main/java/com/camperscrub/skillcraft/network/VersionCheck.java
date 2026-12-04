package com.camperscrub.skillcraft.network;

import com.camperscrub.skillcraft.SkillCraft;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;

/**
 * Turns away a player whose SkillCraft speaks a different network protocol from the server's,
 * with a message naming both versions, instead of a confusing disconnect or odd behaviour later
 * (say, after a modpack update only some players installed). The client sends a
 * {@link HelloPayload} as it joins. Players without the mod send nothing and are let in as before.
 */
public final class VersionCheck {

    /** Bump whenever a payload, or data synced to clients, changes shape. */
    public static final int PROTOCOL = 2;

    private VersionCheck() {
    }

    public static void register() {
        ServerPlayNetworking.registerGlobalReceiver(HelloPayload.TYPE, (payload, context) -> {
            if (!compatible(payload.protocol())) {
                SkillCraft.LOGGER.info("Disconnecting {}: SkillCraft {} (protocol {}), server has {} (protocol {})",
                        context.player().getName().getString(), payload.version(), payload.protocol(),
                        modVersion(), PROTOCOL);
                context.player().connection.disconnect(mismatch(payload.version()));
            }
        });
    }

    /** Pure logic. */
    public static boolean compatible(int clientProtocol) {
        return clientProtocol == PROTOCOL;
    }

    private static Component mismatch(String clientVersion) {
        return Component.translatableWithFallback("skillcraft.disconnect.version",
                "SkillCraft version mismatch: the server has %s, you have %s. Install the server's version to join.",
                modVersion(), clientVersion);
    }

    /** This copy's version from fabric.mod.json, such as "1.0.0". */
    public static String modVersion() {
        return FabricLoader.getInstance().getModContainer(SkillCraft.MOD_ID)
                .map(mod -> mod.getMetadata().getVersion().getFriendlyString())
                .orElse("unknown");
    }
}
