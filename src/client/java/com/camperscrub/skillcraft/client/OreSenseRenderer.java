package com.camperscrub.skillcraft.client;

import com.camperscrub.skillcraft.network.OreSensePayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/** Draws Ore Sense: the outline of each vein the server sent, through walls, in that ore's colour. */
public final class OreSenseRenderer {

    private final BlockOutlineRenderer outlines = new BlockOutlineRenderer(OreColours::colourOf);

    public void register() {
        outlines.register();
        // Handlers run on the client thread.
        ClientPlayNetworking.registerGlobalReceiver(OreSensePayload.TYPE, (payload, context) ->
                outlines.receive(payload.ores(), context.client().level.getGameTime()));
    }
}
