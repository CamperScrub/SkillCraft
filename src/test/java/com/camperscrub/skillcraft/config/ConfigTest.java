package com.camperscrub.skillcraft.config;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfigTest {

    @AfterEach
    void backToDefaults() {
        Config.reset();
    }

    @Test
    void missingFieldsKeepTheirDefaults() {
        SkillCraftConfig config = Config.parse("{\"abilities\": {\"cooldownSeconds\": 120}}");
        assertEquals(120, config.abilities.cooldownSeconds);
        assertEquals(4, config.abilities.readiedSeconds);
        assertEquals(30, config.general.respecLevelsWorth);
        assertEquals(4, config.mining.detonateRadius);
    }

    @Test
    void emptyFileIsAllDefaults() {
        SkillCraftConfig config = Config.parse("{}");
        assertEquals(new SkillCraftConfig().xp.curveBase, config.xp.curveBase);
        assertEquals(5, config.woodcutting.sawmillPlanksPerLog);
    }

    @Test
    void savedJsonReadsBackTheSame() {
        SkillCraftConfig config = new SkillCraftConfig();
        config.mining.jackpotChance = 0.1;
        config.general.milestoneFireworks = false;
        SkillCraftConfig back = Config.parse(Config.toJson(config));
        assertEquals(0.1, back.mining.jackpotChance);
        assertEquals(false, back.general.milestoneFireworks);
    }

    @Test
    void badValuesAreRejectedByName() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> Config.parse("{\"mining\": {\"detonateRadius\": 50}}"));
        assertTrue(e.getMessage().contains("mining.detonateRadius"));
        assertThrows(IllegalArgumentException.class, () -> Config.parse("{\"xp\": {\"curveBase\": 0}}"));
    }

    @Test
    void appliedConfigIsWhatEveryoneReads() {
        int before = Config.version();
        Config.apply("{\"woodcutting\": {\"sawmillPlanksPerLog\": 4}}");
        assertEquals(4, com.camperscrub.skillcraft.skill.woodcutting.Sawmill.planksPerLog());
        assertTrue(Config.version() > before);
        Config.apply("not json {");
        assertEquals(4, Config.get().woodcutting.sawmillPlanksPerLog); // a bad copy is ignored
    }

    @Test
    void xpCurveFollowsTheConfig() {
        var curve = new com.camperscrub.skillcraft.xp.ConfiguredXpCurve();
        long defaultLevelOne = curve.totalXpForLevel(1);
        Config.apply("{\"xp\": {\"curveBase\": 4000}}");
        assertTrue(curve.totalXpForLevel(1) > defaultLevelOne);
        Config.reset();
        assertEquals(defaultLevelOne, curve.totalXpForLevel(1));
    }

    @Test
    void passiveFormulasReadTheConfig() {
        Config.apply("{\"passives\": {\"luckyStrikeBase\": 0.02, \"sweepBaseLogs\": 5}}");
        assertEquals(0.02, com.camperscrub.skillcraft.skill.mining.LuckyStrike.chanceAtLevel(400));
        assertEquals(5, com.camperscrub.skillcraft.skill.woodcutting.Sweep.logsAtLevel(400));
    }
}
