package com.camperscrub.skillcraft.xp;

import com.camperscrub.skillcraft.skill.Skill;

/**
 * The shape of the XP curve: what level 1 costs ({@code base}), how much more each level costs
 * ({@code slope}), and a doubling tail ({@code tailSize}, doubling every {@code tailDoubling}
 * levels) that makes the last levels steep.
 */
public record LinearTailSettings(int maxLevel, long base, double slope, double tailSize, double tailDoubling) {

    public static final LinearTailSettings DEFAULTS = new LinearTailSettings(Skill.MAX_LEVEL, 2000, 17, 55, 111);

    // A "compact constructor": runs before the fields are set, so it can reject bad values.
    public LinearTailSettings {
        if (maxLevel < 1) throw new IllegalArgumentException("maxLevel must be at least 1, got " + maxLevel);
        if (base < 1) throw new IllegalArgumentException("base must be at least 1, got " + base);
        if (slope < 0) throw new IllegalArgumentException("slope cannot be negative, got " + slope);
        if (tailSize < 0) throw new IllegalArgumentException("tailSize cannot be negative, got " + tailSize);
        if (tailDoubling <= 0) throw new IllegalArgumentException("tailDoubling must be positive, got " + tailDoubling);
    }
}
