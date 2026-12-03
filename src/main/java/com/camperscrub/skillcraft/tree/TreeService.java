package com.camperscrub.skillcraft.tree;

import com.camperscrub.skillcraft.data.PerkToggles;
import com.camperscrub.skillcraft.data.PlayerTrees;
import com.camperscrub.skillcraft.data.SkillAttachments;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.xp.SkillLevels;
import net.minecraft.world.entity.player.Player;

import java.util.Optional;

/**
 * Applies {@link TreeRules} to real players and saves the result. The attachment syncs itself to
 * the player's client, so the skills screen always shows what the server has.
 *
 * <p>Perks ask this class what a player owns: {@link #rank} for a bought node, {@link #isOn} for a
 * switchable one and {@link #hasCapstone} for the milestone track.
 */
public final class TreeService {

    private final TreeRules rules;
    private final SkillLevels levels;

    public TreeService(TreeRules rules, SkillLevels levels) {
        this.rules = rules;
        this.levels = levels;
    }

    /** Works on both sides: the attachment syncs to its own player's client (other players read as empty there). */
    public PlayerTrees treesOf(Player player) {
        return player.getAttachedOrElse(SkillAttachments.PLAYER_TREES, PlayerTrees.EMPTY);
    }

    /** Buys the next rank of {@code nodeId} if the rules allow it. Nothing changes otherwise. */
    public BuyResult buy(Player player, Skill skill, String nodeId) {
        PlayerTrees trees = treesOf(player);
        BuyResult result = rules.check(SkillTrees.of(skill), trees.ranks(skill), levels.level(player, skill), nodeId);
        if (result.ok()) {
            player.setAttached(SkillAttachments.PLAYER_TREES,
                    trees.withRank(skill, nodeId, trees.rank(skill, nodeId) + 1));
        }
        return result;
    }

    /**
     * Resets one skill's tree, refunding every point, for {@link TreeRules#respecXpCost()} vanilla
     * experience points, 30 levels' worth counted from zero (free in creative). A player above
     * level 30 loses fewer than 30 levels, since their levels are worth more points each. Other
     * skills' trees are untouched.
     */
    public RespecOutcome respec(Player player, Skill skill) {
        PlayerTrees trees = treesOf(player);
        if (trees.ranks(skill).isEmpty()) {
            return new RespecOutcome(RespecResult.NOTHING_TO_REFUND, 0);
        }
        boolean free = player.hasInfiniteMaterials();
        long points = VanillaXp.total(player.experienceLevel, player.experienceProgress);
        if (!free && points < TreeRules.respecXpCost()) {
            return new RespecOutcome(RespecResult.NOT_ENOUGH_XP, 0);
        }
        int refunded = pointsSpent(player, skill);
        if (!free) {
            takeExperience(player, points, TreeRules.respecXpCost());
        }
        player.setAttached(SkillAttachments.PLAYER_TREES, trees.cleared(skill));
        return new RespecOutcome(RespecResult.OK, refunded);
    }

    /** Ranks owned in a node: 0 if not bought. */
    public int rank(Player player, Skill skill, String nodeId) {
        return treesOf(player).rank(skill, nodeId);
    }

    /** True if the player owns {@code nodeId} and hasn't switched it off (Replanter, Sawmill, Glassblower). */
    public boolean isOn(Player player, Skill skill, String nodeId) {
        return rank(player, skill, nodeId) > 0
                && player.getAttachedOrElse(SkillAttachments.PERK_TOGGLES, PerkToggles.EMPTY).isOn(skill, nodeId);
    }

    /**
     * Switches an owned switchable perk the other way.
     *
     * @return the new state (true = on), or empty if it isn't switchable or isn't owned
     */
    public Optional<Boolean> toggle(Player player, Skill skill, String nodeId) {
        boolean switchable = SkillTrees.of(skill).node(nodeId).map(TreeNode::switchable).orElse(false);
        if (!switchable || rank(player, skill, nodeId) == 0) {
            return Optional.empty();
        }
        PerkToggles toggles = player.getAttachedOrElse(SkillAttachments.PERK_TOGGLES, PerkToggles.EMPTY)
                .flipped(skill, nodeId);
        player.setAttached(SkillAttachments.PERK_TOGGLES, toggles);
        return Optional.of(toggles.isOn(skill, nodeId));
    }

    /** Sets the player's vanilla experience to {@code points - cost}, rebuilding their level and bar. */
    private static void takeExperience(Player player, long points, long cost) {
        int left = (int) Math.max(0, points - cost);
        player.experienceLevel = 0;
        player.experienceProgress = 0;
        player.totalExperience = 0;
        player.giveExperiencePoints(left);
        player.giveExperienceLevels(0); // makes the server resend the bar to the client
    }

    /** True once the skill's level has reached the capstone's milestone. */
    public boolean hasCapstone(Player player, Skill skill, String capstoneId) {
        int level = levels.level(player, skill);
        return SkillTrees.of(skill).capstone(capstoneId)
                .map(capstone -> capstone.unlockedAt(level))
                .orElse(false);
    }

    public int pointsSpent(Player player, Skill skill) {
        return rules.pointsSpent(SkillTrees.of(skill), treesOf(player).ranks(skill));
    }

    public int pointsAvailable(Player player, Skill skill) {
        return rules.pointsAvailable(SkillTrees.of(skill), treesOf(player).ranks(skill), levels.level(player, skill));
    }

    public int level(Player player, Skill skill) {
        return levels.level(player, skill);
    }
}
