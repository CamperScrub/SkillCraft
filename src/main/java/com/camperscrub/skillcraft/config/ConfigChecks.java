package com.camperscrub.skillcraft.config;

/** Fills in sections a file left out, and rejects values that would break the game. */
final class ConfigChecks {

    private ConfigChecks() {
    }

    /** A section missing from the file comes back as null from Gson: use its defaults. */
    static void fill(SkillCraftConfig config) {
        if (config.general == null) config.general = new SkillCraftConfig.General();
        if (config.xp == null) config.xp = new SkillCraftConfig.Xp();
        if (config.abilities == null) config.abilities = new SkillCraftConfig.Abilities();
        if (config.passives == null) config.passives = new SkillCraftConfig.Passives();
        if (config.mining == null) config.mining = new SkillCraftConfig.Mining();
        if (config.woodcutting == null) config.woodcutting = new SkillCraftConfig.Woodcutting();
        if (config.excavation == null) config.excavation = new SkillCraftConfig.Excavation();
        if (config.swordsmanship == null) config.swordsmanship = new SkillCraftConfig.Swordsmanship();
    }

    /** Throws {@link IllegalArgumentException} naming the first bad value. */
    static void check(SkillCraftConfig config) {
        SkillCraftConfig.Xp xp = config.xp;
        atLeast("xp.curveBase", xp.curveBase, 1);
        atLeast("xp.curveSlope", xp.curveSlope, 0);
        atLeast("xp.curveTailSize", xp.curveTailSize, 0);
        above("xp.curveTailDoubling", xp.curveTailDoubling, 0);
        atLeast("xp.killBonusFactor", xp.killBonusFactor, 0);
        atLeast("xp.farmXpFactor", xp.farmXpFactor, 0);
        atLeast("general.respecLevelsWorth", config.general.respecLevelsWorth, 0);
        SkillCraftConfig.Abilities abilities = config.abilities;
        atLeast("abilities.cooldownSeconds", abilities.cooldownSeconds, 0);
        atLeast("abilities.readiedSeconds", abilities.readiedSeconds, 1);
        atLeast("abilities.speedMultiplier", abilities.speedMultiplier, 1);
        atLeast("abilities.oreSenseRadius", abilities.oreSenseRadius, 0);
        between("abilities.masteryCooldownMultiplier", abilities.masteryCooldownMultiplier, 0, 1);
        between("abilities.quickRecoveryPerRank", abilities.quickRecoveryPerRank, 0, 0.3);
        // Big areas are expensive: keep the active perks and searches to sane sizes.
        between("mining.detonateRadius", config.mining.detonateRadius, 1, 8);
        between("mining.veinMinerMaxOres", config.mining.veinMinerMaxOres, 1, 256);
        between("excavation.groundPoundRadius", config.excavation.groundPoundRadius, 1, 10);
        between("excavation.groundPoundDepth", config.excavation.groundPoundDepth, 1, 8);
        between("excavation.dowsingRadius", config.excavation.dowsingRadius, 1, 32);
        between("woodcutting.greenThumbRadius", config.woodcutting.greenThumbRadius, 1, 16);
        between("swordsmanship.whirlwindRadius", config.swordsmanship.whirlwindRadius, 1, 10);
        atLeast("swordsmanship.bladeDancerEvery", config.swordsmanship.bladeDancerEvery, 1);
        atLeast("mining.deepDwellerEveryTicks", config.mining.deepDwellerEveryTicks, 1);
        atLeast("woodcutting.sawmillPlanksPerLog", config.woodcutting.sawmillPlanksPerLog, 1);
    }

    private static void atLeast(String name, double value, double min) {
        if (value < min) {
            throw new IllegalArgumentException(name + " must be at least " + min + ", got " + value);
        }
    }

    private static void above(String name, double value, double min) {
        if (value <= min) {
            throw new IllegalArgumentException(name + " must be more than " + min + ", got " + value);
        }
    }

    private static void between(String name, double value, double min, double max) {
        if (value < min || value > max) {
            throw new IllegalArgumentException(name + " must be between " + min + " and " + max + ", got " + value);
        }
    }
}
