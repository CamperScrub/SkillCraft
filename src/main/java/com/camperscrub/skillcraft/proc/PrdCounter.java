package com.camperscrub.skillcraft.proc;

/** One pseudo-random counter: remembers how many attempts have missed in a row. */
public final class PrdCounter {

    /** Which attempt the next roll is. 1 means "fresh": the chance is C. */
    private int attempt = 1;

    /**
     * Rolls a proc with nominal chance {@code chance}.
     *
     * <p>A chance of 0 or less never procs and leaves the counter alone, so it can't build up.
     * Otherwise the chance on this attempt is {@code min(1, C × attempt)}, where C comes from
     * {@link PseudoRandom#startingChance}. A hit resets the attempt to 1; a miss adds 1.
     *
     * <p>The counter stores the attempt number, not the current chance: a player's chance changes
     * as they level up, and the attempt number still works with the new C.
     */
    public boolean roll(double chance, ChanceSource source) {
        if (chance <= 0) {
            return false;                   // couldn't have proced, so don't build up
        }
        double c = PseudoRandom.startingChance(chance);
        double chanceNow = Math.min(1, c * attempt);
        if (source.nextDouble() < chanceNow) {
            attempt = 1;
            return true;
        }
        attempt += 1;
        return false;
    }

    int attempt() {
        return attempt;
    }
}
