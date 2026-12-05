package com.camperscrub.skillcraft.proc;

/** A chance that grows evenly with a skill's level. Pure logic. */
public final class LevelChance {

    private LevelChance() {
    }

    /** {@code start} at {@code unlockLevel}, {@code end} at {@code maxLevel}, evenly between; clamped outside. */
    public static double between(int level, int unlockLevel, int maxLevel, double start, double end) {
        if (maxLevel <= unlockLevel) {
            return end;
        }
        double progress = Math.clamp((double) (level - unlockLevel) / (maxLevel - unlockLevel), 0.0, 1.0);
        return start + (end - start) * progress;
    }
}
