package com.camperscrub.skillcraft.xp;

import com.camperscrub.skillcraft.skill.Skill;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Spots level-ups by comparing each skill's level with the last time it looked. The client uses
 * it to show level-up toasts from the synced XP. Pure logic: no Minecraft classes.
 */
public final class LevelWatcher {

    /** A skill went from {@code oldLevel} to a higher {@code newLevel} since the last look. */
    public record LevelUp(Skill skill, int oldLevel, int newLevel) {
    }

    private final Map<Skill, Integer> known = new EnumMap<>(Skill.class);

    /**
     * Compares {@code levels} with the levels from the last call, remembers the new ones, and
     * returns a {@link LevelUp} for every skill that went up. A skill it hasn't seen before (the
     * first look after joining) is only remembered; so is a drop (an admin lowering a level).
     */
    public List<LevelUp> update(Map<Skill, Integer> levels) {
        List<LevelUp> levelUps = new ArrayList<>();
        for (Map.Entry<Skill, Integer> entry : levels.entrySet()) {
            Integer before = known.put(entry.getKey(), entry.getValue());
            if (before != null && entry.getValue() > before) {
                levelUps.add(new LevelUp(entry.getKey(), before, entry.getValue()));
            }
        }
        return levelUps;
    }

    /** Forgets everything, for when the player leaves a world. */
    public void reset() {
        known.clear();
    }
}
