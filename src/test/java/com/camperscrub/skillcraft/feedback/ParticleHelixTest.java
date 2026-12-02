package com.camperscrub.skillcraft.feedback;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ParticleHelixTest {

    private static final double DELTA = 1e-9;

    @Test
    void givesTheAskedNumberOfPoints() {
        assertEquals(24, ParticleRing.helix(24, 0.7, 2.0, 2).size());
        assertEquals(0, ParticleRing.helix(0, 0.7, 2.0, 2).size());
    }

    @Test
    void startsAtTheFeetDueEast() {
        ParticleRing.Point first = ParticleRing.helix(24, 0.7, 2.0, 2).get(0);
        assertEquals(0.7, first.x(), DELTA);
        assertEquals(0.0, first.y(), DELTA);
        assertEquals(0.0, first.z(), DELTA);
    }

    @Test
    void endsAtTheTopAfterWholeTurns() {
        List<ParticleRing.Point> helix = ParticleRing.helix(24, 0.7, 2.0, 2);
        ParticleRing.Point last = helix.get(23);
        assertEquals(2.0, last.y(), DELTA, "reaches the full height");
        assertEquals(0.7, last.x(), DELTA, "two whole turns end due east again");
        assertEquals(0.0, last.z(), DELTA);
    }

    @Test
    void everyPointIsOnTheCircle() {
        for (ParticleRing.Point point : ParticleRing.helix(24, 0.7, 2.0, 2)) {
            assertEquals(0.7, Math.hypot(point.x(), point.z()), DELTA);
        }
    }

    @Test
    void risesEvenlyAndTurnsAsItRises() {
        // 5 points over one turn: a quarter turn and a quarter of the height apart
        List<ParticleRing.Point> helix = ParticleRing.helix(5, 1.0, 2.0, 1);
        assertEquals(0.5, helix.get(1).y(), DELTA);
        assertEquals(1.0, helix.get(1).z(), DELTA, "a quarter turn round");
        assertEquals(1.0, helix.get(2).y(), DELTA, "halfway up");
        assertEquals(-1.0, helix.get(2).x(), DELTA, "half a turn round");
    }

    @Test
    void aSinglePointSitsAtTheBottom() {
        ParticleRing.Point only = ParticleRing.helix(1, 0.5, 2.0, 2).get(0);
        assertEquals(0.0, only.y(), DELTA);
        assertEquals(0.5, only.x(), DELTA);
    }
}
