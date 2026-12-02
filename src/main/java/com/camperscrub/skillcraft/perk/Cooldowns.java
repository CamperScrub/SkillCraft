package com.camperscrub.skillcraft.perk;

import java.util.HashMap;
import java.util.Map;

/**
 * Simple per-key cooldowns for keybind actives (Detonate's 60 seconds). Pure logic: ticks are
 * passed in. Like ability timers, they're kept until the server restarts, so relogging can't skip one.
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
}
