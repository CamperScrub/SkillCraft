package com.camperscrub.skillcraft.perk;

import java.util.HashMap;
import java.util.Map;

/**
 * Simple per-key cooldowns for keybind actives (Detonate's 60 seconds). Pure logic: ticks are
 * passed in. A player's cooldowns are saved with them when they leave and restored when they
 * come back (see {@link com.camperscrub.skillcraft.data.SavedCooldowns}), so relogging can't skip one.
 */
public final class Cooldowns<K> {

    private final Map<K, Long> readyAt = new HashMap<>();

    /** Ticks until {@code key} can be used again: 0 if it's ready. */
    public long ticksLeft(K key, long now) {
        return Math.max(0, readyAt.getOrDefault(key, 0L) - now);
    }

    public boolean isReady(K key, long now) {
        return ticksLeft(key, now) == 0;
    }

    /** Starts a {@code ticks}-long cooldown for {@code key} from {@code now}. */
    public void start(K key, long now, long ticks) {
        readyAt.put(key, now + ticks);
    }

    /** Drops {@code key}'s cooldown, for example when the player leaves (it was saved first). */
    public void forget(K key) {
        readyAt.remove(key);
    }
}
