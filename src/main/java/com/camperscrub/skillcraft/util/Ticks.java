package com.camperscrub.skillcraft.util;

/**
 * Game ticks and the seconds players see. Every conversion between the two goes through here, so
 * "20 ticks a second" and "round a countdown up" live in one place. Pure logic.
 */
public final class Ticks {

    public static final int PER_SECOND = 20;

    private Ticks() {
    }

    /** {@code seconds} as game ticks. */
    public static long ofSeconds(long seconds) {
        return seconds * PER_SECOND;
    }

    /** {@code ticks} as seconds, with any fraction kept (10 ticks → 0.5). */
    public static double toSeconds(long ticks) {
        return (double) ticks / PER_SECOND;
    }

    /** Whole seconds left in a countdown, rounded up so it never shows 0 while time remains. */
    public static long toSecondsRoundedUp(long ticks) {
        return Math.ceilDiv(ticks, PER_SECOND);
    }

    /** "3:12" for 192 seconds. */
    public static String minutesAndSeconds(long seconds) {
        return "%d:%02d".formatted(seconds / 60, seconds % 60);
    }

    /** A countdown of {@code ticks} as "m:ss", rounded up: 3 ticks left shows "0:01". */
    public static String countdown(long ticks) {
        return minutesAndSeconds(toSecondsRoundedUp(ticks));
    }
}
