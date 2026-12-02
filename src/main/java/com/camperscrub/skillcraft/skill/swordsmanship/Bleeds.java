package com.camperscrub.skillcraft.skill.swordsmanship;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Every bleed in the world and when each one ticks next. Pure logic: {@code T} is whatever
 * identifies a target, a {@code LivingEntity} in game and a plain String in the tests.
 *
 * <p>A target can carry one <em>passive bleed</em> (from Rupture outside Serrated Strikes) and
 * any number of <em>ability bleeds</em> (from hits while it's active), up to the attacker's max
 * stacks in total. Each bleed keeps its own timer and damage, so ability bleeds keep their
 * Hemorrhage bonus after the ability ends.
 */
public final class Bleeds<T> {

    /** One bleed: who caused it, its damage per tick, when it runs out and when it ticks next. */
    public record Bleed(UUID owner, double damage, long endsAt, long nextTickAt) {
    }

    /** One tick of damage to deal now. */
    public record BleedTick<T>(T target, UUID owner, double damage) {
    }

    private static final class TargetBleeds {
        Bleed passive;
        final List<Bleed> ability = new ArrayList<>();

        int count() {
            return ability.size() + (passive == null ? 0 : 1);
        }
    }

    private final Map<T, TargetBleeds> targets = new LinkedHashMap<>();

    /**
     * A Rupture proc outside Serrated Strikes. Starts or refreshes the target's one passive bleed,
     * keeping its next tick so hitting fast never delays it. Never touches ability bleeds, and
     * does nothing while they already fill all {@code maxStacks}.
     */
    public void applyPassive(T target, UUID owner, double damage, int maxStacks, long now) {
        applyPassive(target, owner, damage, maxStacks, Rupture.DURATION_TICKS, now);
    }

    /** {@link #applyPassive(Object, UUID, double, int, long)} with its own length (Lingering Wounds). */
    public void applyPassive(T target, UUID owner, double damage, int maxStacks, long durationTicks, long now) {
        TargetBleeds bleeds = targets.get(target);
        if (bleeds != null && bleeds.ability.size() >= maxStacks) {
            return;
        }
        if (bleeds == null) {
            bleeds = new TargetBleeds();
            targets.put(target, bleeds);
        }
        long nextTick = bleeds.passive == null ? now + Rupture.TICK_INTERVAL : bleeds.passive.nextTickAt();
        bleeds.passive = new Bleed(owner, damage, now + durationTicks, nextTick);
    }

    /** A sword hit while Serrated Strikes is active: a new bleed first ticks half a second later. */
    public void applyAbility(T target, UUID owner, double damage, int maxStacks, long durationTicks, long now) {
        applyAbility(target, owner, damage, maxStacks, durationTicks, now, Rupture.TICK_INTERVAL);
    }

    /**
     * A sword hit while Serrated Strikes is active, or a spread on kill: an ability bleed lasting
     * {@code durationTicks}. If there's room, it's a new bleed. If the target is full but one of
     * its bleeds is the passive one, that becomes an ability bleed, keeping its next tick. If
     * it's full of ability bleeds, the one ending soonest is refreshed, keeping its next tick;
     * a refresh never shortens a bleed, which matters for spread bleeds with less than 5 seconds.
     *
     * <p>A new bleed first ticks {@code firstTickDelay} after {@code now}: a spread bleed waits for
     * its blood to land. Taking over or refreshing a bleed keeps its next tick.
     */
    public void applyAbility(T target, UUID owner, double damage, int maxStacks, long durationTicks, long now,
                             long firstTickDelay) {
        TargetBleeds bleeds = targets.computeIfAbsent(target, t -> new TargetBleeds());
        if (bleeds.count() < maxStacks) {
            bleeds.ability.add(new Bleed(owner, damage, now + durationTicks, now + firstTickDelay));
        } else if (bleeds.passive != null) {
            bleeds.ability.add(new Bleed(owner, damage, now + durationTicks, bleeds.passive.nextTickAt()));
            bleeds.passive = null;
        } else {
            Bleed soonest = Collections.min(bleeds.ability, Comparator.comparingLong(Bleed::endsAt));
            Bleed refreshed = new Bleed(owner, damage, Math.max(soonest.endsAt(), now + durationTicks), soonest.nextTickAt());
            bleeds.ability.set(bleeds.ability.indexOf(soonest), refreshed);
        }
    }

    /**
     * Called every game tick: a {@link BleedTick} for every bleed that's due, each moved on to its
     * next tick, or removed once that would be past its end.
     */
    public List<BleedTick<T>> tick(long now) {
        List<BleedTick<T>> due = new ArrayList<>();
        Iterator<Map.Entry<T, TargetBleeds>> iterator = targets.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<T, TargetBleeds> entry = iterator.next();
            TargetBleeds bleeds = entry.getValue();
            if (bleeds.passive != null) {
                bleeds.passive = advance(entry.getKey(), bleeds.passive, now, due);
            }
            ListIterator<Bleed> ability = bleeds.ability.listIterator();
            while (ability.hasNext()) {
                Bleed next = advance(entry.getKey(), ability.next(), now, due);
                if (next == null) {
                    ability.remove();
                } else {
                    ability.set(next);
                }
            }
            if (bleeds.count() == 0) {
                iterator.remove();
            }
        }
        return due;
    }

    /** Ticks {@code bleed} if it's due. Returns it moved on, unchanged if not due, or null if it's over. */
    private static <T> Bleed advance(T target, Bleed bleed, long now, List<BleedTick<T>> due) {
        if (now < bleed.nextTickAt()) {
            return bleed;
        }
        due.add(new BleedTick<>(target, bleed.owner(), bleed.damage()));
        long next = bleed.nextTickAt() + Rupture.TICK_INTERVAL;
        return next > bleed.endsAt() ? null : new Bleed(bleed.owner(), bleed.damage(), bleed.endsAt(), next);
    }

    /** Every player with a bleed on {@code target}, each once. A copy, so it's safe to change bleeds while looping. */
    public List<UUID> owners(T target) {
        TargetBleeds bleeds = targets.get(target);
        if (bleeds == null) {
            return List.of();
        }
        Set<UUID> owners = new LinkedHashSet<>();
        if (bleeds.passive != null) {
            owners.add(bleeds.passive.owner());
        }
        for (Bleed bleed : bleeds.ability) {
            owners.add(bleed.owner());
        }
        return List.copyOf(owners);
    }

    /**
     * How many ticks are left on {@code owner}'s longest bleed on {@code target}, passive or
     * ability: 0 if they have none there. Other players' bleeds don't count.
     */
    public long longestTimeLeft(T target, UUID owner, long now) {
        TargetBleeds bleeds = targets.get(target);
        if (bleeds == null) {
            return 0;
        }
        long longest = 0;
        if (bleeds.passive != null && bleeds.passive.owner().equals(owner)) {
            longest = bleeds.passive.endsAt() - now;
        }
        for (Bleed bleed : bleeds.ability) {
            if (bleed.owner().equals(owner)) {
                longest = Math.max(longest, bleed.endsAt() - now);
            }
        }
        return longest;
    }

    /** Every target with a bleed right now. A copy, so it's safe to change bleeds while looping. */
    public List<T> targets() {
        return List.copyOf(targets.keySet());
    }

    /** How many bleeds {@code target} carries, passive and ability together. */
    public int count(T target) {
        TargetBleeds bleeds = targets.get(target);
        return bleeds == null ? 0 : bleeds.count();
    }

    /** Stops all of {@code target}'s bleeds, for example when it dies or leaves the world. */
    public void remove(T target) {
        targets.remove(target);
    }

    public boolean isBleeding(T target) {
        return count(target) > 0;
    }
}