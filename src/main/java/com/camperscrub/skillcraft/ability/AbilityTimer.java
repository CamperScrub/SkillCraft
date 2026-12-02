package com.camperscrub.skillcraft.ability;

/**
 * One player's timer for one super ability. Pure logic: no Minecraft classes.
 *
 * <p>Instead of counting down every tick, it stores the tick each phase ends at. The phase at any
 * moment then follows from comparing {@code now} with those end ticks. {@code now} is the
 * server's tick count, and 0 means "not set".
 */
public final class AbilityTimer {

    private long readiedUntil;
    private long activeUntil;
    private long cooldownUntil;

    /**
     * The phase at tick {@code now}: ACTIVE, COOLDOWN, READIED or READY, checked in that order.
     * Each lasts until just before its end tick, so at exactly {@code activeUntil} the ability
     * has ended.
     */
    public AbilityPhase phase(long now) {
        if (now < activeUntil) {
            return AbilityPhase.ACTIVE;
        } else if (now < cooldownUntil) {
            return AbilityPhase.COOLDOWN;
        } else if (now < readiedUntil) {
            return AbilityPhase.READIED;
        }
        return AbilityPhase.READY;
    }

    /**
     * Readies the ability for {@code readiedTicks}. Only works from READY: otherwise changes
     * nothing and returns false.
     */
    public boolean ready(long now, long readiedTicks) {
        if (phase(now) == AbilityPhase.READY) {
            readiedUntil = now + readiedTicks;
            return true;
        }
        return false;
    }

    /** Puts a readied ability down again, so it goes back to READY. */
    public void lower() {
        readiedUntil = 0;
    }

    /**
     * Starts the ability for {@code activeTicks}. The cooldown starts when it ends, so it runs out
     * {@code activeTicks + cooldownTicks} from now. Only works from READIED: otherwise changes
     * nothing and returns false.
     */
    public boolean activate(long now, long activeTicks, long cooldownTicks) {
        if (phase(now) != AbilityPhase.READIED) {
            return false;
        }
        readiedUntil = 0;
        activeUntil = now + activeTicks;
        cooldownUntil = activeUntil + cooldownTicks;
        return true;
    }

    /**
     * Makes a running ability last {@code ticks} longer. The cooldown moves back with it, so it
     * still starts when the ability ends and is just as long. Only works while ACTIVE.
     */
    public boolean extendActive(long now, long ticks) {
        if (phase(now) != AbilityPhase.ACTIVE || ticks <= 0) {
            return false;
        }
        activeUntil += ticks;
        cooldownUntil += ticks;
        return true;
    }

    /**
     * Takes {@code ticks} off a cooldown in progress, never past {@code now}. Only works while on
     * COOLDOWN.
     */
    public boolean shortenCooldown(long now, long ticks) {
        if (phase(now) != AbilityPhase.COOLDOWN || ticks <= 0) {
            return false;
        }
        cooldownUntil = Math.max(now, cooldownUntil - ticks);
        return true;
    }

    /** Ticks until it can be readied again: what's left of the run plus the cooldown. 0 if it already can. */
    public long ticksUntilReady(long now) {
        return Math.max(0, cooldownUntil - now);
    }

    /** Puts it on a {@code ticks}-long cooldown from {@code now}, for a player rejoining mid-cooldown. */
    public void restoreCooldown(long now, long ticks) {
        readiedUntil = 0;
        activeUntil = 0;
        cooldownUntil = now + ticks;
    }

    /** Ticks until the current phase ends. 0 when READY. */
    public long ticksLeft(long now) {
        return switch (phase(now)) {
            case ACTIVE -> activeUntil - now;
            case COOLDOWN -> cooldownUntil - now;
            case READIED -> readiedUntil - now;
            case READY -> 0;
        };
    }
}
