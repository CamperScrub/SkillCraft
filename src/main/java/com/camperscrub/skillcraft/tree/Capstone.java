package com.camperscrub.skillcraft.tree;

/**
 * A capstone on a skill's milestone track. It isn't bought: it unlocks for free when the skill
 * reaches {@code level}. Pure logic.
 *
 * @param id    stable id, such as "vein_miner"
 * @param level the milestone that unlocks it (250, 500, 750 or 1000)
 */
public record Capstone(String id, int level) {

    public boolean unlockedAt(int skillLevel) {
        return skillLevel >= level;
    }
}
