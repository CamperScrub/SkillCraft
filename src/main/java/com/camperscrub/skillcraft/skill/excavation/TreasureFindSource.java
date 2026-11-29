package com.camperscrub.skillcraft.skill.excavation;

import net.minecraft.server.level.ServerPlayer;

/** Anything that gives Treasure Find: Giga Drill Breaker now, skill tree nodes later. Each 100 adds +100% to every tier. */
@FunctionalInterface
public interface TreasureFindSource {

    double treasureFindFor(ServerPlayer player);
}