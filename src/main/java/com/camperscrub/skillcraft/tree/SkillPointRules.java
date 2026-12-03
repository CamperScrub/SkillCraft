package com.camperscrub.skillcraft.tree;

import com.camperscrub.skillcraft.skill.Skill;

import java.util.List;
import java.util.OptionalInt;

/**
 * When skill points are earned (see design doc: Skill points and the tree). Pure logic.
 *
 * <p>150 points by level 1000, earned evenly along the way (3 every 20 levels, about one every
 * 7). Every tree costs exactly 150 to max (an either/or pair counts once), so a level 1000
 * skill can own everything it's allowed to. Milestones (250, 500, 750 and 1000) give no extra
 * points: each unlocks the skill's next capstone instead (see {@link SkillTree#capstones()}).
 */
public final class SkillPointRules {

    /** Points at level 1000: exactly what every tree costs to max. */
    public static final int POINTS_AT_MAX = 150;
    public static final List<Integer> MILESTONES = List.of(250, 500, 750, Skill.MAX_LEVEL);

    /** Total points a skill has earned by this level, rounded down: 4 at 30, 15 at 100, 150 at 1000. */
    public int pointsAt(int level) {
        int clamped = Math.clamp(level, 0, Skill.MAX_LEVEL);
        return clamped * POINTS_AT_MAX / Skill.MAX_LEVEL;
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
