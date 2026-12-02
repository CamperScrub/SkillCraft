package com.camperscrub.skillcraft.perk;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.DoubleSupplier;

/**
 * Boosts to the vanilla experience orbs a block drops (Spelunker).
 *
 * <p>Vanilla drops the orbs deep inside the break, where it no longer knows who broke the block,
 * so two mixins work together: {@code ServerPlayerGameModeMixin} records who is breaking what for
 * the length of each break, and {@code BlockMixin} asks {@link #apply} when the orbs drop. A stack,
 * because one break can set off others (a Vein Miner chain). Static for the same reason as
 * {@code BreakSpeedBoosts}. Server thread only.
 */
public final class BlockXpBoosts {

    private record Breaking(ServerPlayer player, BlockState state) {
    }

    private static final List<BlockXpBoost> BOOSTS = new CopyOnWriteArrayList<>();
    private static final Deque<Breaking> BREAKING = new ArrayDeque<>();

    private BlockXpBoosts() {
    }

    public static void register(BlockXpBoost boost) {
        BOOSTS.add(boost);
    }

    /** A player started breaking {@code state}. Called by the mixin; pair with {@link #finishBreaking}. */
    public static void startBreaking(ServerPlayer player, BlockState state) {
        BREAKING.push(new Breaking(player, state));
    }

    public static void finishBreaking() {
        BREAKING.poll();
    }

    /**
     * The experience a block drops after every boost, for the break in progress. Unchanged when no
     * player is breaking anything (an explosion, a piston).
     */
    public static int apply(int amount, DoubleSupplier random) {
        Breaking breaking = BREAKING.peek();
        if (breaking == null || amount <= 0) {
            return amount;
        }
        double multiplier = 1;
        for (BlockXpBoost boost : BOOSTS) {
            multiplier *= boost.multiplier(breaking.player(), breaking.state());
        }
        return scale(amount, multiplier, random.getAsDouble());
    }

    /**
     * {@code amount × multiplier}, rounded randomly so the average comes out right: 1 × 1.6 is 2
     * when {@code random} is below 0.6, otherwise 1. {@code random} is from 0 to 1. Pure logic.
     */
    public static int scale(int amount, double multiplier, double random) {
        double exact = amount * multiplier;
        int whole = (int) Math.floor(exact);
        return random < exact - whole ? whole + 1 : whole;
    }
}
