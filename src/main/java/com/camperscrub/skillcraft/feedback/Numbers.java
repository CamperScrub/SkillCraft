package com.camperscrub.skillcraft.feedback;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/** Formats numbers for messages: "1.5", "4", "1.5%". Always a dot, whatever the server's language. */
public final class Numbers {

    private static final DecimalFormat ONE_DECIMAL = new DecimalFormat("0.#", DecimalFormatSymbols.getInstance(Locale.ROOT));

    private Numbers() {
    }

    /** At most one decimal place, with no trailing ".0". */
    public static String decimal(double value) {
        return ONE_DECIMAL.format(value);
    }

    /** A 0-to-1 chance as a percentage: 0.015 → "1.5%". */
    public static String percent(double chance) {
        return decimal(chance * 100) + "%";
    }
}
