package com.camperscrub.skillcraft.skill.herbalism;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Mulcher's tally: spare seeds add up per player until there are enough for a bone meal. Pure
 * logic. Lives in memory, so a restart forgets the part-way count (at most a few seeds).
 */
public final class SeedMulcher {

    private final Map<UUID, Integer> held = new HashMap<>(); // server thread only

    /**
     * Adds seeds to a player's tally and returns the bone meal that makes: one for every
     * {@code perBoneMeal} seeds, keeping the remainder for next time.
     */
    public int add(UUID player, int seeds, int perBoneMeal) {
        if (seeds <= 0) {
            return 0;
        }
        int total = held.getOrDefault(player, 0) + seeds;
        held.put(player, total % perBoneMeal);
        return total / perBoneMeal;
    }

    public void forget(UUID player) {
        held.remove(player);
    }
}
