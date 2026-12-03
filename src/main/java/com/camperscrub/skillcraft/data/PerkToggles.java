package com.camperscrub.skillcraft.data;

import com.camperscrub.skillcraft.skill.NodeRef;

import java.util.HashSet;
import java.util.Set;

/**
 * Which switchable perks (Replanter, Sawmill, Glassblower) a player has turned off. Perks are on unless
 * listed, so buying one turns it on. Stored by {@link NodeRef#key()} ("woodcutting:sawmill"). Immutable.
 */
public record PerkToggles(Set<String> off) {

    public static final PerkToggles EMPTY = new PerkToggles(Set.of());

    public PerkToggles {
        off = Set.copyOf(off);
    }

    public boolean isOn(NodeRef node) {
        return !off.contains(node.key());
    }

    /** A copy with the perk switched the other way. */
    public PerkToggles flipped(NodeRef node) {
        Set<String> updated = new HashSet<>(off);
        if (!updated.remove(node.key())) {
            updated.add(node.key());
        }
        return new PerkToggles(updated);
    }
}
