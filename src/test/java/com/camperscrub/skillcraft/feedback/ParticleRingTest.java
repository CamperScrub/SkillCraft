package com.camperscrub.skillcraft.feedback;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ParticleRingTest {

    private static final double DELTA = 1e-9;

    @Test
    void givesTheAskedNumberOfPoints() {
        assertEquals(24, ParticleRing.points(24, 1.0).size());
        assertEquals(0, ParticleRing.points(0, 1.0).size());
    }

    @Test
    void startsDueEastOfThePlayer() {
        ParticleRing.Offset first = ParticleRing.points(12, 0.6).get(0);
        assertEquals(0.6, first.x(), DELTA);
        assertEquals(0.0, first.z(), DELTA);
    }

    @Test
    void everyPointIsOnTheCircle() {
        for (ParticleRing.Offset point : ParticleRing.points(24, 1.5)) {
            assertEquals(1.5, Math.hypot(point.x(), point.z()), DELTA);
        }
    }

    @Test
    void pointsAreEvenlySpacedAroundTheCircle() {
        List<ParticleRing.Offset> square = ParticleRing.points(4, 1.0);
        assertEquals(1.0, square.get(0).x(), DELTA);
        assertEquals(1.0, square.get(1).z(), DELTA);  // a quarter turn later
        assertEquals(-1.0, square.get(2).x(), DELTA); // half a turn
        assertEquals(-1.0, square.get(3).z(), DELTA); // three quarters
    }
}
