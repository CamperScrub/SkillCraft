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

    /** A point around a centre: east–west ({@code x}), up ({@code y}) and north–south ({@code z}). */
    public record Point(double x, double y, double z) {
    }

    /**
     * {@code count} points on a spiral of {@code radius}, rising evenly from 0 to
     * {@code height} while turning {@code turns} times round. The first is at the bottom, due east
     * ({@code (radius, 0, 0)}); the last is at the top.
     */
    public static List<Point> helix(int count, double radius, double height, double turns) {
        List<Point> points = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            // How far along the spiral this point is: 0 for the first, 1 for the last
            double along = count == 1 ? 0 : i / (count - 1.0);

            double angle = along * 2 * Math.PI * turns;          // that share of 2π × turns
            double y = along * height;              // that share of height

            points.add(new Point(radius * Math.cos(angle), y, radius * Math.sin(angle)));
        }
        return points;
    }
}
