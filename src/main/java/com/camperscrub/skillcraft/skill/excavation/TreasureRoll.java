package com.camperscrub.skillcraft.skill.excavation;

import com.camperscrub.skillcraft.proc.ChanceSource;

import java.util.List;
import java.util.Optional;

/** Treasure Hunter's one roll per block. Pure logic: no Minecraft classes. */
public final class TreasureRoll {

    /** Checked in this order; the first success wins. Mythic isn't here: only Refined Finds reaches it. */
    private static final List<TreasureTier> TOP_DOWN = List.of(
            TreasureTier.LEGENDARY, TreasureTier.EPIC, TreasureTier.RARE, TreasureTier.UNCOMMON, TreasureTier.COMMON);

    private TreasureRoll() {
    }

    /**
     * Which tier this block uncovers, if any. Tiers are checked from Legendary down with a fresh
     * number each, and the first hit wins, so nothing more is drawn after it.
     */
    public static Optional<TreasureTier> roll(int level, double treasureFind, ChanceSource random) {
        for (TreasureTier tier : TOP_DOWN) {
            if (random.nextDouble() < TreasureChances.chance(tier, level, treasureFind)) {
                return Optional.of(tier);
            }
        }
        return Optional.empty();
    }
}