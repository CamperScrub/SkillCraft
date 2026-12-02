package com.camperscrub.skillcraft.data;

import com.camperscrub.skillcraft.skill.Skill;

import java.util.HashSet;
import java.util.Set;

/**
 * Which switchable perks (Replanter, Sawmill, Glassblower) a player has turned off. Perks are on unless
 * listed, so buying one turns it on. Stored as "skill:node" keys. Immutable.
 */
public record PerkToggles(Set<String> off) {

    public static final PerkToggles EMPTY = new PerkToggles(Set.of());

    public PerkToggles {
        off = Set.copyOf(off);
    }

    public boolean isOn(Skill skill, String nodeId) {
        return !off.contains(key(skill, nodeId));
    }

    /** A copy with the perk switched the other way. */
    public PerkToggles flipped(Skill skill, String nodeId) {
        Set<String> updated = new HashSet<>(off);
        String key = key(skill, nodeId);
        if (!updated.remove(key)) {
            updated.add(key);
        }
        return new PerkToggles(updated);
    }

    private static String key(Skill skill, String nodeId) {
        return skill.id() + ":" + nodeId;
    }
}
