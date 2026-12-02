package com.camperscrub.skillcraft.ability;

import net.minecraft.server.level.ServerPlayer;

/**
 * Per-player changes to how long an ability lasts and how long its cooldown is. Skill tree nodes
 * (Extended …, Quick Recovery, Mastery) provide one; {@link AbilityService} just asks.
 */
public interface AbilityTuning {

    /** No changes: base duration and cooldown for everyone. */
    AbilityTuning NONE = new AbilityTuning() {
        @Override
        public long extraActiveTicks(ServerPlayer player, SuperAbility ability) {
            return 0;
        }

        @Override
        public double cooldownMultiplier(ServerPlayer player, SuperAbility ability) {
            return 1;
        }
    };

    /** Ticks added to the ability's base duration for this player. */
    long extraActiveTicks(ServerPlayer player, SuperAbility ability);

    /** The base cooldown is multiplied by this: 1 means unchanged, 0.5 means half as long. */
    double cooldownMultiplier(ServerPlayer player, SuperAbility ability);
}
