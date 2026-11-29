package com.camperscrub.skillcraft.ability;

/**
 * What the ability HUD shows for a {@link AbilityMirror.Status}: how full its bar is and the time
 * text. Pure logic: no Minecraft classes.
 */
public final class AbilityDisplay {

    private static final long COOLDOWN_TICKS = (long) AbilityTimings.COOLDOWN_SECONDS * AbilityTimings.TICKS_PER_SECOND;

    private AbilityDisplay() {
    }

    /**
     * How full the bar is, 0 to 1. While active it drains from full; on cooldown it refills from
     * empty; ready and readied have no bar. Clamped, since a status can arrive a tick late.
     */
    public static float barFill(AbilityMirror.Status status) {
        return switch (status.phase()) {
            case ACTIVE -> status.activeTicks() <= 0 ? 0 : clamp((float) status.ticksLeft() / status.activeTicks());
            case COOLDOWN -> clamp(1 - (float) status.ticksLeft() / COOLDOWN_TICKS);
            default -> 0;
        };
    }

    /** "14s" while active, "3:12" on cooldown, nothing otherwise. Seconds round up, so it never shows 0s early. */
    public static String timeLeft(AbilityMirror.Status status) {
        long seconds = Math.ceilDiv(status.ticksLeft(), AbilityTimings.TICKS_PER_SECOND);
        return switch (status.phase()) {
            case ACTIVE -> seconds + "s";
            case COOLDOWN -> AbilityTimings.minutesAndSeconds(seconds);
            default -> "";
        };
    }

    private static float clamp(float value) {
        return Math.max(0, Math.min(1, value));
    }
}
