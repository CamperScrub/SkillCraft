package com.camperscrub.skillcraft.ability;

import net.minecraft.server.level.ServerPlayer;

/**
 * What the player sees and hears at each ability moment. {@link AbilityService} decides when
 * things happen; this decides how they look and sound.
 */
public interface AbilityFeedback {

    /** Tried to ready an ability below its unlock level. */
    void locked(ServerPlayer player, SuperAbility ability);

    void readied(ServerPlayer player, SuperAbility ability);

    /** Lowered with the key, or the readied window ran out. */
    void lowered(ServerPlayer player, SuperAbility ability);

    /** Tried to ready it while on cooldown, with {@code ticksLeft} to go. */
    void onCooldown(ServerPlayer player, SuperAbility ability, long ticksLeft);

    void activated(ServerPlayer player, SuperAbility ability);

    void woreOff(ServerPlayer player, SuperAbility ability);

    /** The cooldown is over. */
    void refreshed(ServerPlayer player, SuperAbility ability);
}
