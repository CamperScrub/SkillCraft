package com.camperscrub.skillcraft.perk;

import java.util.HashMap;
import java.util.Map;

/**
 * The client's copy of its key actives' cooldowns, kept from what the server sends. Pure logic:
 * times are the client's game time in ticks. Client thread only.
 */
public final class ActiveCooldownMirror {

    private record Cooldown(long endsAt, long total) {
    }

    private final Map<String, Cooldown> cooldowns = new HashMap<>();

    /** The server said {@code active} has {@code ticksLeft} of a {@code totalTicks} cooldown left. */
    public void update(String active, long now, long ticksLeft, long totalTicks) {
        cooldowns.put(active, new Cooldown(now + ticksLeft, Math.max(totalTicks, ticksLeft)));
    }

    /** Ticks until it's ready: 0 if it is. */
    public long ticksLeft(String active, long now) {
        Cooldown cooldown = cooldowns.get(active);
        return cooldown == null ? 0 : Math.max(0, cooldown.endsAt() - now);
    }

    /** How far the cooldown has refilled, 0 just used to 1 ready. */
    public float refilled(String active, long now) {
        Cooldown cooldown = cooldowns.get(active);
        if (cooldown == null || cooldown.total() <= 0) {
            return 1;
        }
        return 1 - Math.min(1f, (float) ticksLeft(active, now) / cooldown.total());
    }

    public void clear() {
        cooldowns.clear();
    }
}
