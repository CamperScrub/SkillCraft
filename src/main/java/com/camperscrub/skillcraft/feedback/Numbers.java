package com.camperscrub.skillcraft.feedback;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Formats numbers for messages and screens: "1.5", "4", "1.5%", "12,500". Always a dot and a
 * comma, whatever the server's or player's language, so the text matches the language files.
 *
 * <p>{@link DecimalFormat} isn't thread-safe, and in singleplayer the server thread (action bar
 * messages) and the client thread (the skills screen) both format numbers, so each thread gets
 * its own formatter.
 */
public final class Numbers {

    private static final ThreadLocal<DecimalFormat> ONE_DECIMAL = format("0.#");
    private static final ThreadLocal<DecimalFormat> TWO_DECIMALS = format("0.##");

    private Numbers() {
    }

    /** At most one decimal place, with no trailing ".0". */
    public static String decimal(double value) {
        return ONE_DECIMAL.get().format(value);
    }

    /** A 0-to-1 chance as a percentage: 0.015 → "1.5%". */
    public static String percent(double chance) {
        return decimal(chance * 100) + "%";
    }

    /** At most two decimal places, no trailing zeros: 0.25 → "0.25", 2.0 → "2". For descriptions. */
    public static String precise(double value) {
        return TWO_DECIMALS.get().format(value);
    }

    /** A 0-to-1 fraction as a percentage with up to two decimals: 0.0125 → "1.25%". */
    public static String precisePercent(double fraction) {
        return precise(fraction * 100) + "%";
    }

    /** A whole number with thousands separators: 12500 → "12,500". */
    public static String grouped(long value) {
        return String.format(Locale.ROOT, "%,d", value);
    }

    private static ThreadLocal<DecimalFormat> format(String pattern) {
        return ThreadLocal.withInitial(() -> new DecimalFormat(pattern, DecimalFormatSymbols.getInstance(Locale.ROOT)));
    }
}
