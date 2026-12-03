package com.camperscrub.skillcraft.skill.swordsmanship;

import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.tree.TreeService;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Swordsmanship's critical hit nodes, called from {@code PlayerMixin} inside vanilla's attack:
 * <ul>
 *   <li><b>Blade Dancer</b> (level 500 capstone): every third sword hit in a row on the same
 *   target is a critical hit for certain, dealing 2× instead of 1.5×.</li>
 *   <li><b>Keen Edge</b>: +5% critical damage per rank (1.5× becomes 1.7× at rank 4, and Blade
 *   Dancer's 2× becomes 2.2×).</li>
 * </ul>
 * Server side only; the client keeps vanilla's own prediction. The tree service is set once at
 * startup.
 */
public final class CritPerks {

    public static final double VANILLA_CRIT = 1.5;

    public static double bladeDancerCrit() {
        return Config.get().swordsmanship.bladeDancerCrit;
    }

    public static int bladeDancerEvery() {
        return Config.get().swordsmanship.bladeDancerEvery;
    }

    /** Which target a player has been hitting and how many hits in a row. */
    private record Streak(UUID target, int hits) {
    }

    private static TreeService trees;
    private static final Map<UUID, Streak> streaks = new HashMap<>(); // server thread only
    /** True between a Blade Dancer hit's crit check and its damage. */
    private static boolean dancing;

    private CritPerks() {
    }

    /**
     * Gives the mixin its tree service, and forgets a player's streak when they leave and every
     * streak when the server stops (a singleplayer world closing). Call once at startup.
     */
    public static void install(TreeService treeService) {
        trees = treeService;
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> forget(handler.getPlayer().getUUID()));
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            streaks.clear();
            dancing = false;
        });
    }

    /** Vanilla is checking whether this attack is a crit: Blade Dancer may force it. */
    public static boolean critical(Player attacker, Entity target, boolean vanilla) {
        dancing = false;
        if (trees == null || !(attacker instanceof ServerPlayer player) || !player.getMainHandItem().is(ItemTags.SWORDS)) {
            return vanilla;
        }
        Streak streak = streaks.get(player.getUUID());
        int hits = streak != null && streak.target().equals(target.getUUID()) ? streak.hits() + 1 : 1;
        streaks.put(player.getUUID(), new Streak(target.getUUID(), hits));
        if (isDanceHit(hits) && trees.hasCapstone(player, SwordsmanshipNodes.BLADE_DANCER)) {
            dancing = true;
            return true;
        }
        return vanilla;
    }

    /** The crit multiplier for the attack whose crit check just ran. */
    public static float multiplier(Player attacker, float vanilla) {
        if (trees == null || !(attacker instanceof ServerPlayer player) || !player.getMainHandItem().is(ItemTags.SWORDS)) {
            return vanilla;
        }
        int keenEdge = trees.rank(player, SwordsmanshipNodes.KEEN_EDGE);
        return (float) multiplier(dancing, keenEdge);
    }

    /** The crit multiplier for a Blade Dancer hit or a normal one, with Keen Edge. Pure logic. */
    public static double multiplier(boolean bladeDancer, int keenEdgeRank) {
        double base = bladeDancer ? bladeDancerCrit() : VANILLA_CRIT;
        return base + keenEdgeRank * SwordsmanshipNodes.keenEdgeCrit();
    }

    /** True for the 3rd, 6th, 9th… hit in a row. Pure logic. */
    public static boolean isDanceHit(int hitsInARow) {
        return hitsInARow > 0 && hitsInARow % bladeDancerEvery() == 0;
    }

    private static void forget(UUID player) {
        streaks.remove(player);
    }
}
