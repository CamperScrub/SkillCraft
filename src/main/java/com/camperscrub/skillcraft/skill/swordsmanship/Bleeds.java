package com.camperscrub.skillcraft.skill.swordsmanship;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Every bleed in the world and when each one ticks next. Pure logic: {@code T} is whatever
 * identifies a target, a {@code LivingEntity} in game and a plain String in the tests.
 *
 * <p>For now each target has at most one bleed, from passive Rupture. Serrated Strikes will add
 * stacking "ability bleeds" alongside it later.
 */
public final class Bleeds<T> {

    /** One bleed: who caused it, its damage per tick, when it runs out and when it ticks next. */
    public record Bleed(UUID owner, double damage, long endsAt, long nextTickAt) {
    }

    /** One tick of damage to deal now. */
    public record BleedTick<T>(T target, UUID owner, double damage) {
    }

    private final Map<T, Bleed> passive = new LinkedHashMap<>();

    /**
     * A Rupture proc on {@code target} at tick {@code now}. Bleeds don't stack: a new bleed ticks
     * first at {@code now + TICK_INTERVAL}; an existing one takes the new owner, damage and end
     * time but keeps its next tick, so hitting fast never delays (or speeds up) the ticks.
     */
    public void applyPassive(T target, UUID owner, double damage, long now) {
        Bleed existing = passive.get(target);
        long nextTick = existing == null ? now + Rupture.TICK_INTERVAL : existing.nextTickAt();
        passive.put(target, new Bleed(owner, damage, now + Rupture.DURATION_TICKS, nextTick));
    }

    /**
     * Called every game tick: a {@link BleedTick} for every bleed that's due, each moved on to its
     * next tick, or removed once that would be past its end.
     */
    public List<BleedTick<T>> tick(long now) {
        List<BleedTick<T>> due = new ArrayList<>();
        Iterator<Map.Entry<T, Bleed>> iterator = passive.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<T, Bleed> entry = iterator.next();
            Bleed bleed = entry.getValue();
            if (now < bleed.nextTickAt()) {
                continue;
            }
            due.add(new BleedTick<>(entry.getKey(), bleed.owner(), bleed.damage()));
            long next = bleed.nextTickAt() + Rupture.TICK_INTERVAL;
            if (next > bleed.endsAt()) {
                iterator.remove();
            } else {
                entry.setValue(new Bleed(bleed.owner(), bleed.damage(), bleed.endsAt(), next));
            }
        }
        return due;
    }

    /** Stops {@code target}'s bleed, for example when it dies or leaves the world. */
    public void remove(T target) {
        passive.remove(target);
    }

    public boolean isBleeding(T target) {
        return passive.containsKey(target);
    }
}