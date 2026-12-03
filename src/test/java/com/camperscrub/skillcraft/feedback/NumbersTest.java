package com.camperscrub.skillcraft.feedback;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NumbersTest {

    @Test
    void decimalsDropATrailingZero() {
        assertEquals("1.5", Numbers.decimal(1.5));
        assertEquals("4", Numbers.decimal(4.0));
        assertEquals("70", Numbers.decimal(70));
    }

    @Test
    void percentsTurnFractionsIntoPercentages() {
        assertEquals("1.5%", Numbers.percent(0.015));
        assertEquals("4%", Numbers.percent(0.04));
        assertEquals("50%", Numbers.percent(0.5));
        assertEquals("100%", Numbers.percent(1.0000000000000002), "floating-point noise is hidden");
    }

    @Test
    void preciseKeepsUpToTwoDecimals() {
        assertEquals("0.25", Numbers.precise(0.25));
        assertEquals("2", Numbers.precise(2.0));
        assertEquals("1.25%", Numbers.precisePercent(0.0125));
    }

    @Test
    void groupedUsesCommasWhateverTheLanguage() {
        assertEquals("1,395", Numbers.grouped(1395));
        assertEquals("12,500,000", Numbers.grouped(12_500_000));
    }
}
