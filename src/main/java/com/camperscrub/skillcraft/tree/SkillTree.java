package com.camperscrub.skillcraft.tree;

import com.camperscrub.skillcraft.SkillCraft;
import com.camperscrub.skillcraft.skill.Skill;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * One skill's tree: its branches of buyable nodes and its free milestone track of capstones.
 * Immutable and pure logic. The four trees themselves are in {@link SkillTrees}.
 */
public final class SkillTree {

    private final Skill skill;
    private final Map<String, TreeNode> nodes; // in the order they were added: branch by branch, top down
    private final List<Capstone> capstones;

    private SkillTree(Skill skill, Map<String, TreeNode> nodes, List<Capstone> capstones) {
        this.skill = skill;
        this.nodes = nodes;
        this.capstones = capstones;
    }

    public static Builder builder(Skill skill) {
        return new Builder(skill);
    }

    public Skill skill() {
        return skill;
    }

    /** Every node, branch by branch, each branch top down. */
    public List<TreeNode> nodes() {
        return List.copyOf(nodes.values());
    }

    public Optional<TreeNode> node(String id) {
        return Optional.ofNullable(nodes.get(id));
    }

    /** The milestone track, lowest level first. */
    public List<Capstone> capstones() {
        return capstones;
    }

    public Optional<Capstone> capstone(String id) {
        return capstones.stream().filter(capstone -> capstone.id().equals(id)).findFirst();
    }

    /** Points to buy everything that can be owned at once: an either/or pair counts once. */
    public int totalCost() {
        int total = 0;
        Set<String> counted = new HashSet<>();
        for (TreeNode node : nodes.values()) {
            if (node.excludes().map(counted::contains).orElse(false)) {
                continue; // the other side of this pair is already counted
            }
            counted.add(node.id());
            total += node.totalCost();
        }
        return total;
    }

    /** For example "tree.skillcraft.mining.rich_veins": a node's or capstone's display name. */
    public String translationKey(String id) {
        return "tree." + SkillCraft.MOD_ID + "." + skill.id() + "." + id;
    }

    /** For example "tree.skillcraft.mining.rich_veins.desc": what a node or capstone does. */
    public String descriptionKey(String id) {
        return translationKey(id) + ".desc";
    }

    /** For example "tree.skillcraft.mining.branch.prospector": a branch's column heading. */
    public String branchTranslationKey(String branch) {
        return translationKey("branch." + branch);
    }

    /**
     * Builds a tree branch by branch. Each node's parent is the node added just before it in the
     * same branch, so a branch reads top down like the design doc.
     */
    public static final class Builder {

        private final Skill skill;
        private final Map<String, TreeNode> nodes = new LinkedHashMap<>();
        private final List<Capstone> capstones = new ArrayList<>();
        private String branch;
        private String previous;

        private Builder(Skill skill) {
            this.skill = skill;
        }

        /** The four capstones, unlocked in this order at the milestones 250, 500, 750 and 1000. */
        public Builder capstones(String... ids) {
            List<Integer> milestones = SkillPointRules.MILESTONES;
            if (ids.length != milestones.size()) {
                throw new IllegalArgumentException("Need one capstone per milestone, got " + ids.length);
            }
            for (int i = 0; i < ids.length; i++) {
                capstones.add(new Capstone(ids[i], milestones.get(i)));
            }
            return this;
        }

        /** Starts a new branch; its first node has no parent. */
        public Builder branch(String name) {
            branch = name;
            previous = null;
            return this;
        }

        public Builder node(String id, int minLevel, int maxRank, int costPerRank) {
            return node(id, minLevel, maxRank, costPerRank, false);
        }

        /** A node the player can switch off and on again once bought, such as Sawmill. */
        public Builder switchable(String id, int minLevel, int maxRank, int costPerRank) {
            return node(id, minLevel, maxRank, costPerRank, true);
        }

        private Builder node(String id, int minLevel, int maxRank, int costPerRank, boolean switchable) {
            add(new TreeNode(id, branch(), minLevel, maxRank, costPerRank,
                    Optional.ofNullable(previous), Optional.empty(), switchable));
            previous = id;
            return this;
        }

        /** An either/or pair in one slot: same parent, same gate and cost, and each locks the other. */
        public Builder choice(String first, String second, int minLevel, int maxRank, int costPerRank) {
            Optional<String> parent = Optional.ofNullable(previous);
            add(new TreeNode(first, branch(), minLevel, maxRank, costPerRank, parent, Optional.of(second), false));
            add(new TreeNode(second, branch(), minLevel, maxRank, costPerRank, parent, Optional.of(first), false));
            previous = first; // a node below a choice needs either side (see TreeRules)
            return this;
        }

        public SkillTree build() {
            if (capstones.isEmpty()) {
                throw new IllegalStateException(skill.id() + " tree has no capstones");
            }
            for (Capstone capstone : capstones) {
                if (nodes.containsKey(capstone.id())) {
                    throw new IllegalStateException("Capstone and node share an id: " + capstone.id());
                }
            }
            return new SkillTree(skill, Collections.unmodifiableMap(new LinkedHashMap<>(nodes)),
                    List.copyOf(capstones));
        }

        private String branch() {
            if (branch == null) {
                throw new IllegalStateException("Call branch(...) before adding nodes");
            }
            return branch;
        }

        private void add(TreeNode node) {
            if (nodes.putIfAbsent(node.id(), node) != null) {
                throw new IllegalArgumentException("Duplicate node id in " + skill.id() + " tree: " + node.id());
            }
        }
    }
}
