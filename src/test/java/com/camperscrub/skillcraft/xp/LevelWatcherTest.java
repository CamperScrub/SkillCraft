package com.camperscrub.skillcraft.xp;

import com.camperscrub.skillcraft.skill.Skill;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class LevelWatcherTest {

    private static Map<Skill, Integer> levels(int mining, int woodcutting) {
        Map<Skill, Integer> levels = new EnumMap<>(Skill.class);
        levels.put(Skill.MINING, mining);
        levels.put(Skill.WOODCUTTING, woodcutting);
        return levels;
    }

    @Test
    void theFirstLookOnlyRemembers() {
        LevelWatcher watcher = new LevelWatcher();
        assertEquals(List.of(), watcher.update(levels(50, 10)), "joining a world isn't a level-up");
    }

    @Test
    void aRiseIsALevelUp() {
        LevelWatcher watcher = new LevelWatcher();
        watcher.update(levels(40, 10));
        assertEquals(List.of(new LevelWatcher.LevelUp(Skill.MINING, 40, 41)), watcher.update(levels(41, 10)));
    }

    @Test
    void aJumpOfSeveralLevelsIsOneLevelUp() {
        LevelWatcher watcher = new LevelWatcher();
        watcher.update(levels(40, 10));
        assertEquals(List.of(new LevelWatcher.LevelUp(Skill.MINING, 40, 52)), watcher.update(levels(52, 10)));
    }

    @Test
    void nothingChangedMeansNothingToReport() {
        LevelWatcher watcher = new LevelWatcher();
        watcher.update(levels(40, 10));
        assertEquals(List.of(), watcher.update(levels(40, 10)));
    }

    @Test
    void eachSkillIsWatchedOnItsOwn() {
        LevelWatcher watcher = new LevelWatcher();
        watcher.update(levels(40, 10));
        assertEquals(List.of(new LevelWatcher.LevelUp(Skill.MINING, 40, 41), new LevelWatcher.LevelUp(Skill.WOODCUTTING, 10, 12)),
                watcher.update(levels(41, 12)));
    }

    @Test
    void aDropIsNotALevelUpButIsRemembered() {
        LevelWatcher watcher = new LevelWatcher();
        watcher.update(levels(40, 10));
        assertEquals(List.of(), watcher.update(levels(5, 10)), "an admin lowered it");
        assertEquals(List.of(new LevelWatcher.LevelUp(Skill.MINING, 5, 6)), watcher.update(levels(6, 10)));
    }

    @Test
    void aSkillSeenForTheFirstTimeLaterIsOnlyRemembered() {
        LevelWatcher watcher = new LevelWatcher();
        watcher.update(Map.of(Skill.MINING, 40));
        assertEquals(List.of(), watcher.update(levels(40, 10)), "woodcutting was new, not levelled");
    }

    @Test
    void resetForgetsEverything() {
        LevelWatcher watcher = new LevelWatcher();
        watcher.update(levels(40, 10));
        watcher.reset();
        assertEquals(List.of(), watcher.update(levels(90, 90)), "after leaving a world, the next look is a first look again");
    }
}
