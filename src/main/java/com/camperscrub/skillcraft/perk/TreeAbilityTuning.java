package com.camperscrub.skillcraft.perk;

import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.ability.AbilityTimings;
import com.camperscrub.skillcraft.ability.AbilityTuning;
import com.camperscrub.skillcraft.ability.SuperAbility;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.tree.TreeService;
import net.minecraft.server.level.ServerPlayer;

import java.util.Map;

/**
 * The ability nodes every tree shares: Extended … (+3 s per rank), Quick Recovery (−10% cooldown
 * per rank) and the level 1000 Mastery capstone (half the cooldown). Quick Recovery multiplies
 * with Mastery, so the shortest cooldown is 240 s × 0.7 × 0.5 = 84 s.
 */
public final class TreeAbilityTuning implements AbilityTuning {

    public static int extraSecondsPerRank() {
        return Config.get().abilities.extendedSecondsPerRank;
    }

    public static double quickRecoveryPerRank() {
        return Config.get().abilities.quickRecoveryPerRank;
    }

    public static double masteryMultiplier() {
        return Config.get().abilities.masteryCooldownMultiplier;
    }

    public static final String QUICK_RECOVERY = "quick_recovery";
    public static final String MASTERY = "mastery";

    /** Each skill's "Extended …" node. */
    private static final Map<Skill, String> EXTENDED = Map.of(
            Skill.MINING, "extended_breaker",
            Skill.WOODCUTTING, "extended_frenzy",
            Skill.EXCAVATION, "extended_drill",
            Skill.SWORDSMANSHIP, "extended_strikes");

    private final TreeService trees;

    public TreeAbilityTuning(TreeService trees) {
        this.trees = trees;
    }

    @Override
    public long extraActiveTicks(ServerPlayer player, SuperAbility ability) {
        String extended = EXTENDED.get(ability.skill());
        if (extended == null) {
            return 0;
        }
        return (long) trees.rank(player, ability.skill(), extended) * extraSecondsPerRank()
                * AbilityTimings.TICKS_PER_SECOND;
    }

    @Override
    public double cooldownMultiplier(ServerPlayer player, SuperAbility ability) {
        return cooldownMultiplier(trees.rank(player, ability.skill(), QUICK_RECOVERY),
                trees.hasCapstone(player, ability.skill(), MASTERY));
    }

    /** Quick Recovery's −10% per rank times Mastery's half. Pure logic: 0 ranks, no Mastery → 1. */
    /** The node that makes {@code skill}'s ability last longer (Extended Breaker and so on). */
    public static String extendedNode(Skill skill) {
        return EXTENDED.get(skill);
    }

    public static double cooldownMultiplier(int quickRecoveryRanks, boolean mastered) {
        double multiplier = 1 - quickRecoveryPerRank() * quickRecoveryRanks;
        return mastered ? multiplier * masteryMultiplier() : multiplier;
    }
}
