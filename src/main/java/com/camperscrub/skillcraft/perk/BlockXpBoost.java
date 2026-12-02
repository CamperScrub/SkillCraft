package com.camperscrub.skillcraft.perk;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;

/** Something that changes the vanilla experience a block drops when a player breaks it. */
@FunctionalInterface
public interface BlockXpBoost {

    /** What the block's experience is multiplied by: 1 means unchanged. */
    double multiplier(ServerPlayer player, BlockState state);
}
