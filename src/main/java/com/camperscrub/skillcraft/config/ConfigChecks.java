package com.camperscrub.skillcraft.config;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Locale;
import java.util.Set;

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
        if (config.herbalism == null) config.herbalism = new SkillCraftConfig.Herbalism();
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
        between("abilities.oreSenseRadius", abilities.oreSenseRadius, 0, 32);
        between("abilities.masteryCooldownMultiplier", abilities.masteryCooldownMultiplier, 0, 1);
        between("abilities.quickRecoveryPerRank", abilities.quickRecoveryPerRank, 0, 0.3);
        // Big areas are expensive: keep the active perks and searches to sane sizes.
        between("mining.detonateRadius", config.mining.detonateRadius, 1, 8);
        between("mining.ultimineBaseBlocks", config.mining.ultimineBaseBlocks, 1, 256);
        between("mining.ultimineBlocksPerRank", config.mining.ultimineBlocksPerRank, 0, 64);
        between("excavation.groundPoundWidth", config.excavation.groundPoundWidth, 1, 10);
        between("excavation.groundPoundDepth", config.excavation.groundPoundDepth, 1, 8);
        between("excavation.dowsingRadius", config.excavation.dowsingRadius, 1, 32);
        between("woodcutting.greenThumbRadius", config.woodcutting.greenThumbRadius, 1, 16);
        between("swordsmanship.whirlwindRadius", config.swordsmanship.whirlwindRadius, 1, 10);
        atLeast("swordsmanship.bladeDancerEvery", config.swordsmanship.bladeDancerEvery, 1);
        atLeast("mining.deepDwellerEveryTicks", config.mining.deepDwellerEveryTicks, 1);
        atLeast("woodcutting.sawmillPlanksPerLog", config.woodcutting.sawmillPlanksPerLog, 1);
        between("mining.detonateRange", config.mining.detonateRange, 1, 64);
        between("woodcutting.hurlRange", config.woodcutting.hurlRange, 1, 64);
        between("excavation.groundPoundRange", config.excavation.groundPoundRange, 1, 64);
        between("mining.magnetismRadius", config.mining.magnetismRadius, 0, 16);
        between("woodcutting.forestWalkerReach", config.woodcutting.forestWalkerReach, 0, 16);
        between("woodcutting.leafBonusExtraRolls", config.woodcutting.leafBonusExtraRolls, 0, 10);
        between("swordsmanship.wideSpreadTargetsPerRank", config.swordsmanship.wideSpreadTargetsPerRank, 0, 10);
        between("swordsmanship.wideSpreadReachPerRank", config.swordsmanship.wideSpreadReachPerRank, 0, 4);
        SkillCraftConfig.Herbalism herbalism = config.herbalism;
        atLeast("herbalism.mulcherSeedsPerBoneMeal", herbalism.mulcherSeedsPerBoneMeal, 1);
        atLeast("herbalism.growthPulseEveryTicks", herbalism.growthPulseEveryTicks, 1);
        between("herbalism.growthPulseRadius", herbalism.growthPulseRadius, 1, 8);
        between("herbalism.sunlitSurgeRadiusPerRank", herbalism.sunlitSurgeRadiusPerRank, 0, 2);
        between("herbalism.patchRadius", herbalism.patchRadius, 0, 3);
        between("herbalism.widerStrokesRadiusPerRank", herbalism.widerStrokesRadiusPerRank, 0, 2);
        between("herbalism.wideTillRadiusPerRank", herbalism.wideTillRadiusPerRank, 0, 3);
        checkEveryNumber(config);
    }

    /** The one value that may be negative: it's a Y level. */
    private static final Set<String> MAY_BE_NEGATIVE = Set.of("mining.deepDwellerBelowY");

    /**
     * Every number in every section: never negative, and chances and fractions of health at most
     * 1 (100%). Read by reflection, so a value added later is checked without listing it here.
     */
    private static void checkEveryNumber(SkillCraftConfig config) {
        for (Field section : SkillCraftConfig.class.getFields()) {
            if (Modifier.isStatic(section.getModifiers())
                    || section.getType().getEnclosingClass() != SkillCraftConfig.class) {
                continue;
            }
            Object values = read(section, config);
            for (Field field : section.getType().getFields()) {
                Class<?> type = field.getType();
                if (Modifier.isStatic(field.getModifiers()) || !type.isPrimitive() || type == boolean.class) {
                    continue;
                }
                String name = section.getName() + "." + field.getName();
                double value = ((Number) read(field, values)).doubleValue();
                if (!MAY_BE_NEGATIVE.contains(name)) {
                    atLeast(name, value, 0);
                }
                if (isFraction(field.getName())) {
                    between(name, value, 0, 1);
                }
            }
        }
    }

    /** Chances ("jackpotChance"), and fractions of a whole ("treasureStartFraction", "lungeHealth"). */
    private static boolean isFraction(String field) {
        return field.toLowerCase(Locale.ROOT).contains("chance") || field.endsWith("Fraction")
                || field.endsWith("Health");
    }

    private static Object read(Field field, Object owner) {
        try {
            return field.get(owner);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Config field isn't public: " + field.getName(), e);
        }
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
