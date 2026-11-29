package com.camperscrub.skillcraft.feedback;

/**
 * The launch velocity that throws a particle onto a target. Pure logic: no Minecraft classes.
 *
 * <p>Vanilla moves a particle like this every tick:
 * <ol>
 *   <li>{@code yd -= 0.04 × gravity}</li>
 *   <li>move by {@code (xd, yd, zd)}</li>
 *   <li>{@code xd, yd, zd *= friction}</li>
 * </ol>
 * So it curves up and over, slowing a little each tick.
 */
public final class BallisticArc {

    /** Blocks per tick, as {@code xd, yd, zd}. */
    public record Velocity(double x, double y, double z) {
    }

    private BallisticArc() {
    }

    /**
     * The starting velocity that lands a particle exactly {@code (dx, dy, dz)} away after
     * {@code ticks} ticks.
     *
     * <p>Two sums do all the work. Count ticks {@code k} from 1 to {@code ticks}; {@code power}
     * starts at 1 and is multiplied by {@code friction} after each tick:
     * <ul>
     *   <li>{@code reach}: the total of every tick's {@code power}. A speed of 1 that slows by
     *       friction covers this far in {@code ticks} ticks.</li>
     *   <li>{@code sumOfReaches}: the total of {@code reach} as it stood after each tick. Gravity
     *       pulls down by {@code fall = 0.04 × gravity} more every tick, and this is how far
     *       those pulls add up to.</li>
     * </ul>
     */
    public static Velocity launch(double dx, double dy, double dz, int ticks, float gravity, float friction) {
        double fall = 0.04 * gravity;
        double reach = 0;
        double sumOfReaches = 0;
        double power = 1;
        for (int tick = 1; tick <= ticks; tick++) {
            reach += power;
            sumOfReaches += reach;
            power *= friction;
        }

        return new Velocity(
                dx / reach,
                (dy + fall * sumOfReaches) / reach,
                dz / reach);
    }
}
