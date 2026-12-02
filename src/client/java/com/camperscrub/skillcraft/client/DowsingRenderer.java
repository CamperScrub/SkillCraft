package com.camperscrub.skillcraft.client;

import com.camperscrub.skillcraft.network.DowsingPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BrushableBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Draws Dowsing: suspicious sand in sandy yellow and suspicious gravel in grey, through walls. */
public final class DowsingRenderer {

    private static final int SAND = 0xFFF0D98C;
    private static final int GRAVEL = 0xFFB8B2AC;

    private final BlockOutlineRenderer outlines = new BlockOutlineRenderer(DowsingRenderer::colourOf);

    public void register() {
        outlines.register();
        // Handlers run on the client thread.
        ClientPlayNetworking.registerGlobalReceiver(DowsingPayload.TYPE, (payload, context) ->
                outlines.receive(payload.blocks(), context.client().level.getGameTime()));
    }

    /** 0 once the block has been brushed or dug since the last scan. */
    private static int colourOf(BlockState state) {
        if (!(state.getBlock() instanceof BrushableBlock)) {
            return 0;
        }
        return state.is(Blocks.SUSPICIOUS_GRAVEL) ? GRAVEL : SAND;
    }
}
