package com.camperscrub.skillcraft.skill.swordsmanship;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.damagesource.DamageSource;

import java.util.Optional;

public final class SwordAttack {

    private SwordAttack() {
    }

    /**
     * The player who dealt this damage with a sword in melee, if there is one. Arrows, thrown
     * tridents, bleed ticks and creative players don't count.
     */
    public static Optional<ServerPlayer> attacker(DamageSource source) {
        if (source.getEntity() instanceof ServerPlayer player
                && source.getDirectEntity() == player
                && player.getMainHandItem().is(ItemTags.SWORDS)
                && !player.isCreative()) {
            return Optional.of(player);
        }
        return Optional.empty();
    }
}