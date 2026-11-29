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
}
