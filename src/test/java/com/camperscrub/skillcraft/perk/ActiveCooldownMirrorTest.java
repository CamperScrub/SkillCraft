package com.camperscrub.skillcraft.perk;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ActiveCooldownMirrorTest {

    @Test
    void countsDownFromWhatTheServerSaid() {
        ActiveCooldownMirror mirror = new ActiveCooldownMirror();
        assertEquals(0, mirror.ticksLeft("mining:detonate", 100));
        assertEquals(1, mirror.refilled("mining:detonate", 100));

        mirror.update("mining:detonate", 100, 1200, 1200);
        assertEquals(1200, mirror.ticksLeft("mining:detonate", 100));
        assertEquals(0, mirror.refilled("mining:detonate", 100), 1e-6);
        assertEquals(600, mirror.ticksLeft("mining:detonate", 700));
        assertEquals(0.5, mirror.refilled("mining:detonate", 700), 1e-6);
        assertEquals(0, mirror.ticksLeft("mining:detonate", 5000));
        assertEquals(1, mirror.refilled("mining:detonate", 5000), 1e-6);
    }

    @Test
    void everyKeyActiveIsInItsSkillsTree() {
        for (var skill : com.camperscrub.skillcraft.skill.Skill.values()) {
            if (KeyActiveInfo.of(skill).isEmpty()) {
                continue; // Herbalism has none
            }
            KeyActiveInfo info = KeyActiveInfo.of(skill).get();
            assertEquals(info, KeyActiveInfo.byKey(info.key()).orElseThrow());
            assertTrue(com.camperscrub.skillcraft.tree.SkillTrees.of(skill).node(info.node().id()).isPresent(),
                    info.key());
        }
    }
}
