package com.camperscrub.skillcraft.perk;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.DoubleSupplier;

/**
 * The durability savers that {@code ItemStackMixin} applies when a player's tool takes damage.
 *
 * <p>Static for the same reason as {@code BreakSpeedBoosts}: a mixin can't be given its
 * dependencies through a constructor. The composition root registers into it and nothing else
 * reads it.
 */
public final class DurabilitySavers {

    private static final List<DurabilitySaver> SAVERS = new CopyOnWriteArrayList<>();

    private DurabilitySavers() {
    }

    public static void register(DurabilitySaver saver) {
        SAVERS.add(saver);
    }

    /** Every saver's chance for this tool added up, at most 1. */
    public static double saveChance(ServerPlayer player, ItemStack stack) {
        double chance = 0;
        for (DurabilitySaver saver : SAVERS) {
            chance += saver.saveChance(player, stack);
        }
        return Math.min(chance, 1);
    }

    /**
     * The damage left when each of {@code amount} points has a {@code saveChance} chance of being
     * skipped. {@code random} gives numbers from 0 (inclusive) to 1 (exclusive). Pure logic.
     */
    public static int reduce(int amount, double saveChance, DoubleSupplier random) {
        if (amount <= 0 || saveChance <= 0) {
            return amount;
        }
        int kept = 0;
        for (int i = 0; i < amount; i++) {
            if (random.getAsDouble() >= saveChance) {
                kept++;
            }
        }
        return kept;
    }
}
