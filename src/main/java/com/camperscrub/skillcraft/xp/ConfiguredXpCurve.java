package com.camperscrub.skillcraft.xp;

import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.config.SkillCraftConfig;
import com.camperscrub.skillcraft.skill.Skill;

/**
 * The XP curve from {@code config/skillcraft.json}. Rebuilds its table when the config changes
 * (a reload on the server, or the server's copy arriving on the client), so every caller can keep
 * the one instance.
 */
public final class ConfiguredXpCurve implements XpCurve {

    private XpCurve curve;
    private int builtFor = -1;

    private XpCurve curve() {
        int version = Config.version();
        if (version != builtFor || curve == null) {
            SkillCraftConfig.Xp xp = Config.get().xp;
            curve = new LinearTailXpCurve(new LinearTailSettings(Skill.MAX_LEVEL,
                    xp.curveBase, xp.curveSlope, xp.curveTailSize, xp.curveTailDoubling));
            builtFor = version;
        }
        return curve;
    }

    @Override
    public int maxLevel() {
        return Skill.MAX_LEVEL;
    }

    @Override
    public long totalXpForLevel(int level) {
        return curve().totalXpForLevel(level);
    }

    @Override
    public int levelForXp(long currentXp) {
        return curve().levelForXp(currentXp);
    }

    @Override
    public float progressToNextLevel(long currentXp) {
        return curve().progressToNextLevel(currentXp);
    }
}
