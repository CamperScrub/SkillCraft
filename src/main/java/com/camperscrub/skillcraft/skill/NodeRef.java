package com.camperscrub.skillcraft.skill;

import com.camperscrub.skillcraft.SkillCraft;

import java.util.Objects;

/**
 * One node or capstone in a skill's tree, named by its skill and its id. Perks, the trees and the
 * screens refer to nodes through these, so a node id can never be paired with the wrong skill:
 * {@code MiningNodes.RICH_VEINS} carries {@code Skill.MINING} with it. Pure logic.
 *
 * @param skill the tree it's in
 * @param id    its id within that tree, such as "rich_veins". Ids are saved in worlds, so never
 *              rename one after release.
 */
public record NodeRef(Skill skill, String id) {

    public NodeRef {
        Objects.requireNonNull(skill, "skill");
        Objects.requireNonNull(id, "id");
    }

    /** "mining:rich_veins": unique across every tree. How saves and the network name a node. */
    public String key() {
        return skill.id() + ":" + id;
    }

    /** "tree.skillcraft.mining.rich_veins": its display name. */
    public String translationKey() {
        return "tree." + SkillCraft.MOD_ID + "." + skill.id() + "." + id;
    }

    /** "tree.skillcraft.mining.rich_veins.desc": what it does. */
    public String descriptionKey() {
        return translationKey() + ".desc";
    }

    /**
     * This node, after checking it's in {@code expected}'s tree. For perks wired to a super ability
     * and one of its tree's nodes, so a node from another skill fails at start-up.
     *
     * @throws IllegalArgumentException if it's in another skill's tree
     */
    public NodeRef requireIn(Skill expected) {
        if (skill != expected) {
            throw new IllegalArgumentException(this + " is not in the " + expected.id() + " tree");
        }
        return this;
    }

    @Override
    public String toString() {
        return key();
    }
}
