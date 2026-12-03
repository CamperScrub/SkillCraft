package com.camperscrub.skillcraft.tree;

import com.camperscrub.skillcraft.skill.NodeRef;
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

    /** The node or capstone {@code id} of this tree as a {@link NodeRef}, whether or not it exists. */
    public NodeRef ref(String id) {
        return new NodeRef(skill, id);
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
        return ref(id).translationKey();
    }

    /** For example "tree.skillcraft.mining.rich_veins.desc": what a node or capstone does. */
    public String descriptionKey(String id) {
        return ref(id).descriptionKey();
    }

    /** For example "tree.skillcraft.mining.branch.prospector": a branch's column heading. */
    public String branchTranslationKey(String branch) {
        return translationKey("branch." + branch);
    }

    /**
     * Builds a tree branch by branch. Each node's parent is the node added just before it in the
     * same branch, so a branch reads top down like the design doc. Nodes are given as
     * {@link NodeRef}s, and one from another skill's tree is refused, so a tree can't be wired to
     * the wrong skill's node by mistake.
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
        public Builder capstones(NodeRef... refs) {
            List<Integer> milestones = SkillPointRules.MILESTONES;
            if (refs.length != milestones.size()) {
                throw new IllegalArgumentException("Need one capstone per milestone, got " + refs.length);
            }
            for (int i = 0; i < refs.length; i++) {
                capstones.add(new Capstone(id(refs[i]), milestones.get(i)));
            }
            return this;
        }

        /** Starts a new branch; its first node has no parent. */
        public Builder branch(String name) {
            branch = name;
            previous = null;
            return this;
        }

        public Builder node(NodeRef ref, int minLevel, int maxRank, int costPerRank) {
            return node(ref, minLevel, maxRank, costPerRank, false);
        }

        /** A node the player can switch off and on again once bought, such as Sawmill. */
        public Builder switchable(NodeRef ref, int minLevel, int maxRank, int costPerRank) {
            return node(ref, minLevel, maxRank, costPerRank, true);
        }

        private Builder node(NodeRef ref, int minLevel, int maxRank, int costPerRank, boolean switchable) {
            String id = id(ref);
            add(new TreeNode(id, branch(), minLevel, maxRank, costPerRank,
                    Optional.ofNullable(previous), Optional.empty(), switchable));
            previous = id;
            return this;
        }

        /** An either/or pair in one slot: same parent, same gate and cost, and each locks the other. */
        public Builder choice(NodeRef first, NodeRef second, int minLevel, int maxRank, int costPerRank) {
            String firstId = id(first);
            String secondId = id(second);
            Optional<String> parent = Optional.ofNullable(previous);
            add(new TreeNode(firstId, branch(), minLevel, maxRank, costPerRank, parent, Optional.of(secondId), false));
            add(new TreeNode(secondId, branch(), minLevel, maxRank, costPerRank, parent, Optional.of(firstId), false));
            previous = firstId; // a node below a choice needs either side (see TreeRules)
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

        /** The node's id in this tree, refusing a node from another skill's tree. */
        private String id(NodeRef ref) {
            if (ref.skill() != skill) {
                throw new IllegalArgumentException(ref + " belongs to the " + ref.skill().id() + " tree, not "
                        + skill.id());
            }
            return ref.id();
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
