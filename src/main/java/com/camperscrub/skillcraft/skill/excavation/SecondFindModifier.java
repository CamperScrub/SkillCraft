package com.camperscrub.skillcraft.skill.excavation;

import net.minecraft.server.level.ServerPlayer;

/**
 * Changes a player's Refined Finds second find chance: Keen Eye adds to it, Buried Riches doubles
 * it during Giga Drill Breaker. The treasure handler applies them in order, then caps at 100%.
 */
@FunctionalInterface
public interface SecondFindModifier {

    double modify(ServerPlayer player, double chance);
}
