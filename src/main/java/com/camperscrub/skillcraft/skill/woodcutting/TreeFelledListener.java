package com.camperscrub.skillcraft.skill.woodcutting;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/** Told by {@link SweepHandler} each time a player brings a whole natural tree down: Replanter, Golden Harvest. */
@FunctionalInterface
public interface TreeFelledListener {

    void onFelled(ServerPlayer player, ServerLevel level, FelledTree tree);
}
