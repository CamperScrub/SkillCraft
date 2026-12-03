package com.camperscrub.skillcraft.feedback;

import com.camperscrub.skillcraft.skill.Skill;

/**
 * A skill card's frame on the skills screen. It upgrades at the milestones, so each one shows at
 * a glance. Pure logic: no Minecraft classes. Colours are 0xRRGGBB.
 *
 * @param minLevel   the first level with this frame
 * @param border     the frame's colour (unused for {@link #NONE})
 * @param glintEvery milliseconds between glints sweeping across the frame, 0 for none
 */
public enum SkillTier {
    NONE(0, 0x555555, 0),
    BRONZE(250, 0xB87333, 4000),
    SILVER(500, 0xC9D1D9, 3500),
    GOLD(750, 0xF2C12E, 2500),
    DIAMOND(Skill.MAX_LEVEL, 0xB9F2FF, 0);

    private final int minLevel;
    private final int border;
    private final long glintEvery;

    SkillTier(int minLevel, int border, long glintEvery) {
        this.minLevel = minLevel;
        this.border = border;
        this.glintEvery = glintEvery;
    }

    public int minLevel() {
        return minLevel;
    }

    public int border() {
        return border;
    }

    public long glintEvery() {
        return glintEvery;
    }

    /** The frame for a skill level: the highest tier whose level has been reached. */
    public static SkillTier forLevel(int level) {
        SkillTier best = NONE;
        for (SkillTier tier : values()) {
            if (level >= tier.minLevel) {
                best = tier;
            }
        }
        return best;
    }
}
