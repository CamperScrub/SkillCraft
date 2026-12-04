package com.camperscrub.skillcraft.perk;

import com.camperscrub.skillcraft.ability.AbilityTimings;
import com.camperscrub.skillcraft.ability.AbilityTuning;
import com.camperscrub.skillcraft.ability.SuperAbility;
import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.skill.NodeRef;
import com.camperscrub.skillcraft.skill.SharedNodes;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.skill.excavation.ExcavationNodes;
import com.camperscrub.skillcraft.skill.herbalism.HerbalismNodes;
import com.camperscrub.skillcraft.skill.mining.MiningNodes;
import com.camperscrub.skillcraft.skill.swordsmanship.SwordsmanshipNodes;
import com.camperscrub.skillcraft.skill.woodcutting.WoodcuttingNodes;
import com.camperscrub.skillcraft.tree.TreeService;
import com.camperscrub.skillcraft.util.Ticks;
import net.minecraft.server.level.ServerPlayer;

import java.util.Map;

/**
 * The ability nodes every tree shares: Extended … (+3 s per rank), Quick Recovery (−10% cooldown
 * per rank) and the level 1000 Mastery capstone (half the cooldown). Quick Recovery multiplies
 * with Mastery, so the shortest cooldown is 240 s × 0.7 × 0.5 = 84 s.
 *
 * <p>The maths is in static methods so the skills screen shows exactly what the server applies.
 */
public final class TreeAbilityTuning implements AbilityTuning {

    /** Each skill's "Extended …" node. */
    private static final Map<Skill, NodeRef> EXTENDED = Map.of(
            Skill.MINING, MiningNodes.EXTENDED_BREAKER,
            Skill.WOODCUTTING, WoodcuttingNodes.EXTENDED_FRENZY,
            Skill.EXCAVATION, ExcavationNodes.EXTENDED_DRILL,
            Skill.HERBALISM, HerbalismNodes.EXTENDED_SURGE,
            Skill.SWORDSMANSHIP, SwordsmanshipNodes.EXTENDED_STRIKES);

    private final TreeService trees;

    public TreeAbilityTuning(TreeService trees) {
        this.trees = trees;
    }

    public static int extraSecondsPerRank() {
        return Config.get().abilities.extendedSecondsPerRank;
    }

    public static double quickRecoveryPerRank() {
        return Config.get().abilities.quickRecoveryPerRank;
    }

    public static double masteryMultiplier() {
        return Config.get().abilities.masteryCooldownMultiplier;
    }

    /** The node that makes {@code skill}'s ability last longer (Extended Breaker and so on). */
    public static NodeRef extendedNode(Skill skill) {
        return EXTENDED.get(skill);
    }

    /** Seconds the Extended node adds at {@code rank}. Pure logic. */
    public static int extraSeconds(int rank) {
        return rank * extraSecondsPerRank();
    }

    /** Quick Recovery's −10% per rank times Mastery's half. Pure logic: 0 ranks, no Mastery → 1. */
    public static double cooldownMultiplier(int quickRecoveryRanks, boolean mastered) {
        double multiplier = 1 - quickRecoveryPerRank() * quickRecoveryRanks;
        return mastered ? multiplier * masteryMultiplier() : multiplier;
    }

    /** The ability's cooldown in whole seconds with these nodes. Pure logic. */
    public static long cooldownSeconds(int quickRecoveryRanks, boolean mastered) {
        return Math.round(AbilityTimings.cooldownSeconds() * cooldownMultiplier(quickRecoveryRanks, mastered));
    }

    @Override
    public long extraActiveTicks(ServerPlayer player, SuperAbility ability) {
        NodeRef extended = extendedNode(ability.skill());
        return extended == null ? 0 : Ticks.ofSeconds(extraSeconds(trees.rank(player, extended)));
    }

    @Override
    public double cooldownMultiplier(ServerPlayer player, SuperAbility ability) {
        Skill skill = ability.skill();
        return cooldownMultiplier(trees.rank(player, SharedNodes.quickRecovery(skill)),
                trees.hasCapstone(player, SharedNodes.mastery(skill)));
    }
}
