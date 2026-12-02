package com.camperscrub.skillcraft.tree;

import java.util.List;
import java.util.OptionalInt;

/**
 * When skill points are earned (see design doc: Skill points and the tree). Pure logic.
 *
 * <p>One point every 10 levels, so 100 by level 1000. Milestones (250, 500, 750 and 1000) give no
 * points: each unlocks the skill's next capstone instead (see {@link SkillTree#capstones()}).
 */
public final class SkillPointRules {

    public static final int LEVELS_PER_POINT = 10;
    public static final List<Integer> MILESTONES = List.of(250, 500, 750, 1000);

    /** Total points a skill has earned by this level: one per 10 levels. */
    public int pointsAt(int level) {
        return Math.max(level, 0) / LEVELS_PER_POINT;
    }

    /** Points gained going from oldLevel to newLevel. */
    public int pointsEarned(int oldLevel, int newLevel) {
        return pointsAt(newLevel) - pointsAt(oldLevel);
    }

    /** The highest milestone in (oldLevel, newLevel], or empty if none was crossed. */
    public OptionalInt milestoneCrossed(int oldLevel, int newLevel) {
        for (int i = MILESTONES.size() - 1; i >= 0; i--) {
            int milestone = MILESTONES.get(i);
            if (milestone > oldLevel && milestone <= newLevel) {
                return OptionalInt.of(milestone);
            }
        }
        return OptionalInt.empty();
    }
}
