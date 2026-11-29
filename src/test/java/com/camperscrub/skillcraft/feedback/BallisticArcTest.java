package com.camperscrub.skillcraft.feedback;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BallisticArcTest {

    private static final double DELTA = 1e-9;
    private static final float GRAVITY = 0.75f;  // the blood drop's
    private static final float FRICTION = 0.98f;

    /** Flies a particle exactly as vanilla's Particle.tick does: gravity, then move, then friction. */
    private static double[] fly(BallisticArc.Velocity velocity, int ticks, float gravity, float friction) {
        double x = 0, y = 0, z = 0;
        double xd = velocity.x(), yd = velocity.y(), zd = velocity.z();
        for (int tick = 0; tick < ticks; tick++) {
            yd -= 0.04 * (double) gravity;
            x += xd;
            y += yd;
            z += zd;
            xd *= friction;
            yd *= friction;
            zd *= friction;
        }
        return new double[]{x, y, z};
    }

    private static void assertLandsOn(double dx, double dy, double dz, int ticks, float gravity, float friction) {
        BallisticArc.Velocity velocity = BallisticArc.launch(dx, dy, dz, ticks, gravity, friction);
        double[] end = fly(velocity, ticks, gravity, friction);
        assertEquals(dx, end[0], DELTA, "x");
        assertEquals(dy, end[1], DELTA, "y");
        assertEquals(dz, end[2], DELTA, "z");
    }

    @Test
    void reachesATargetOnTheSameLevel() {
        assertLandsOn(3, 0, 0, 14, GRAVITY, FRICTION);
    }

    @Test
    void reachesTargetsUphillDownhillAndDiagonal() {
        assertLandsOn(2, 1.5, -1, 14, GRAVITY, FRICTION);
        assertLandsOn(-3.5, -2, 2.5, 18, GRAVITY, FRICTION);
    }

    @Test
    void worksWithoutFrictionOrGravity() {
        assertLandsOn(4, 1, 0, 10, 0, 1);
        assertLandsOn(4, 1, 0, 10, GRAVITY, 1);
    }

    @Test
    void aOneTickHopStillLands() {
        assertLandsOn(0.5, 0.2, 0.1, 1, GRAVITY, FRICTION);
    }

    @Test
    void itArcsUpwardFirstForATargetOnTheSameLevel() {
        BallisticArc.Velocity velocity = BallisticArc.launch(3, 0, 0, 14, GRAVITY, FRICTION);
        assertTrue(velocity.y() > 0, "thrown upward, so it falls back down onto the target");
        double[] halfway = fly(velocity, 7, GRAVITY, FRICTION);
        assertTrue(halfway[1] > 0.5, "well above the line between the two mobs at the halfway point");
    }
}
