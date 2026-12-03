package com.camperscrub.skillcraft.data;

import com.camperscrub.skillcraft.perk.KeyActiveInfo;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SavedCooldownsTest {

    @Test
    void activesAreSavedBySkillAndNode() {
        assertEquals("active.mining:detonate", SavedCooldowns.activeName(KeyActiveInfo.DETONATE));
        assertTrue(SavedCooldowns.isSavedAs(KeyActiveInfo.DETONATE, "active.mining:detonate"));
    }

    @Test
    void olderSavesWithTheNodeIdAloneStillLoad() {
        assertTrue(SavedCooldowns.isSavedAs(KeyActiveInfo.HURL, "active.hurl"));
    }

    @Test
    void otherNamesDoNotMatch() {
        assertFalse(SavedCooldowns.isSavedAs(KeyActiveInfo.DETONATE, "active.hurl"));
        assertFalse(SavedCooldowns.isSavedAs(KeyActiveInfo.DETONATE, "active.woodcutting:detonate"));
        assertFalse(SavedCooldowns.isSavedAs(KeyActiveInfo.DETONATE, "ability.detonate"));
    }
}
