package com.camperscrub.skillcraft.data;

import com.camperscrub.skillcraft.skill.NodeRef;
import com.camperscrub.skillcraft.skill.Skill;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

/**
 * One player's bought tree nodes: for each skill, node id → rank owned. Nodes never bought are
 * left out (rank 0). Immutable: "changing" it returns a new object.
 *
 * <p>Capstones aren't stored here: they come from the skill's level.
 */
public record PlayerTrees(Map<Skill, Map<String, Integer>> ranks) {

    public static final PlayerTrees EMPTY = new PlayerTrees(Map.of());

    public PlayerTrees {
        Map<Skill, Map<String, Integer>> copy = new EnumMap<>(Skill.class);
        for (Map.Entry<Skill, Map<String, Integer>> entry : ranks.entrySet()) {
            Map<String, Integer> owned = new HashMap<>();
            for (Map.Entry<String, Integer> node : entry.getValue().entrySet()) {
                int rank = node.getValue();
                if (rank < 0) throw new IllegalArgumentException("Rank cannot be negative: " + node);
                if (rank > 0) owned.put(node.getKey(), rank); // rank 0 is the same as not bought
            }
            if (!owned.isEmpty()) copy.put(entry.getKey(), Map.copyOf(owned));
        }
        ranks = Map.copyOf(copy); // our own unmodifiable copy, all the way down
    }

    /** Every node bought in one skill's tree, with its rank. Empty if none. */
    public Map<String, Integer> ranks(Skill skill) {
        return ranks.getOrDefault(skill, Map.of());
    }

    /** The rank owned in one node: 0 if never bought. */
    public int rank(Skill skill, String nodeId) {
        return ranks(skill).getOrDefault(nodeId, 0);
    }

    /** The rank owned in one node: 0 if never bought. */
    public int rank(NodeRef node) {
        return rank(node.skill(), node.id());
    }

    /** A copy with one node's rank replaced. Never changes this object. */
    public PlayerTrees withRank(Skill skill, String nodeId, int rank) {
        Map<Skill, Map<String, Integer>> updated = new HashMap<>(ranks);
        Map<String, Integer> skillRanks = new HashMap<>(ranks(skill));
        skillRanks.put(nodeId, rank);
        updated.put(skill, skillRanks);
        return new PlayerTrees(updated);
    }

    /** A copy with one skill's tree emptied (a respec). Other skills are untouched. */
    public PlayerTrees cleared(Skill skill) {
        Map<Skill, Map<String, Integer>> updated = new HashMap<>(ranks);
        updated.remove(skill);
        return new PlayerTrees(updated);
    }
}
