package com.camperscrub.skillcraft.feedback;

import java.util.ArrayList;
import java.util.List;

/** Evenly spaced points on a flat circle around a spot, for rings of particles. Pure logic. */
public final class ParticleRing {

    /** How far a point is from the centre, east–west ({@code x}) and north–south ({@code z}). */
    public record Offset(double x, double z) {
    }

    private ParticleRing() {
    }

    /**
     * {@code count} points on a circle of {@code radius}, evenly spaced, starting due east (+x)
     * and going round. Point {@code i} is {@code i / count} of a full turn round the circle.
     */
    public static List<Offset> points(int count, double radius) {
        List<Offset> points = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            double angle = 2 * Math.PI * i / count;
            points.add(new Offset(radius * Math.cos(angle), radius * Math.sin(angle)));
        }
        return points;
    }
}
