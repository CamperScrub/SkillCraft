package com.camperscrub.skillcraft.skill.herbalism;

import com.camperscrub.skillcraft.tree.TreeService;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

import java.util.function.Predicate;

/**
 * Light Step: you never trample farmland. The farmland mixin asks {@link #protects}; the server
 * installs the answer when it starts, and until then (or on a client) nobody is protected.
 */
public final class LightStep {

    private static volatile Predicate<Entity> check = entity -> false;

    private LightStep() {
    }

    public static void install(TreeService trees) {
        check = entity -> entity instanceof ServerPlayer player && trees.rank(player, HerbalismNodes.LIGHT_STEP) > 0;
    }

    /** True if {@code entity} is a player with Light Step, so farmland they land on stays farmland. */
    public static boolean protects(Entity entity) {
        return check.test(entity);
    }
}
