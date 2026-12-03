package com.camperscrub.skillcraft.ability;

import com.camperscrub.skillcraft.util.Players;
import com.camperscrub.skillcraft.xp.SkillLevels;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Runs every player's super abilities on the server: readying, activating, ending and cooldowns.
 * Server thread only.
 *
 * <p>Timers are kept by player UUID and never forgotten on logout, so relogging can't skip a
 * cooldown. They reset when the server restarts.
 */
public final class AbilityService {

    /**
     * What's left of one ability's cooldown when its player leaves, to be put back by
     * {@link #restore} when they return.
     *
     * @param ticksLeft    ticks until it can be readied again
     * @param fullCooldown the whole cooldown it was on, for the HUD's bar
     */
    public record SavedCooldown(long ticksLeft, long fullCooldown) {
    }

    /** A timer plus the phase it was in last tick, so the tick can spot when a phase ends. */
    private static final class Tracked {
        final AbilityTimer timer = new AbilityTimer();
        AbilityPhase lastPhase = AbilityPhase.READY;
        /** The last activation's length (with any extensions) and cooldown, and when it started. */
        long activeTicks;
        long cooldownTicks;
        long activatedAt = -1;
    }

    private final List<SuperAbility> abilities;
    private final SkillLevels levels;
    private final AbilityStatusListener status;
    private final AbilityFeedback feedback;
    private final AbilityTuning tuning;
    private final Map<UUID, Map<String, Tracked>> timers = new HashMap<>();

    public AbilityService(List<SuperAbility> abilities, SkillLevels levels, AbilityStatusListener status,
                          AbilityFeedback feedback, AbilityTuning tuning) {
        this.abilities = List.copyOf(abilities);
        this.levels = levels;
        this.status = status;
        this.feedback = feedback;
        this.tuning = tuning;
    }

    /** The ready key: readies the held tool's ability, or lowers it if already readied. */
    public void pressReadyKey(ServerPlayer player) {
        Optional<SuperAbility> held = abilityForHeldTool(player);
        if (held.isEmpty()) {
            return;
        }
        SuperAbility ability = held.get();
        if (levels.level(player, ability.skill()) < AbilityTimings.UNLOCK_LEVEL) {
            feedback.locked(player, ability);
            return;
        }
        Tracked tracked = tracked(player, ability);
        long now = now(player);
        switch (tracked.timer.phase(now)) {
            case READY -> {
                tracked.timer.ready(now, AbilityTimings.readiedTicks());
                changed(player, ability, tracked, now);
                feedback.readied(player, ability);
            }
            case READIED -> {
                tracked.timer.lower();
                changed(player, ability, tracked, now);
                feedback.lowered(player, ability);
            }
            case COOLDOWN -> {
                feedback.onCooldown(player, ability, tracked.timer.ticksLeft(now));
            }
            case ACTIVE -> {
                // Already running: nothing to do.
            }
        }
    }

    /** The player started breaking a block: activates their readied ability if this block counts. */
    public void onStartBreaking(ServerPlayer player, BlockState state) {
        abilityForHeldTool(player)
                .filter(ability -> ability.activatesOn(state))
                .ifPresent(ability -> activate(player, ability));
    }

    /** The player attacked an entity: activates their readied ability if this target counts. */
    public void onAttack(ServerPlayer player, Entity target) {
        abilityForHeldTool(player)
                .filter(ability -> ability.activatesOnAttack(target))
                .ifPresent(ability -> activate(player, ability));
    }

    private void activate(ServerPlayer player, SuperAbility ability) {
        Tracked tracked = tracked(player, ability);
        long now = now(player);
        int level = levels.level(player, ability.skill());
        long active = tunedActiveTicks(player, ability, level);
        long cooldown = tunedCooldownTicks(player, ability);
        if (tracked.timer.activate(now, active, cooldown)) {
            tracked.activeTicks = active;
            tracked.cooldownTicks = cooldown;
            tracked.activatedAt = now;
            ability.start(player, level);
            changed(player, ability, tracked, now);
            feedback.activated(player, ability);
        }
    }

    /** True while {@code ability} is running for {@code player}. */
    public boolean isActive(ServerPlayer player, SuperAbility ability) {
        if (Players.isFake(player)) {
            return false; // a machine may share its owner's UUID: it doesn't share their ability
        }
        Map<String, Tracked> mine = timers.get(player.getUUID());
        Tracked tracked = mine == null ? null : mine.get(ability.id());
        return tracked != null && tracked.timer.phase(now(player)) == AbilityPhase.ACTIVE;
    }

    /** The tick {@code ability} last activated, or -1 if it isn't running now. */
    public long activeSince(ServerPlayer player, SuperAbility ability) {
        return isActive(player, ability) ? tracked(player, ability).activatedAt : -1;
    }

    /**
     * Makes a running ability last {@code ticks} longer (Overdrive). The cooldown still starts
     * when it ends. Returns false, changing nothing, if it isn't running.
     */
    public boolean extendActive(ServerPlayer player, SuperAbility ability, long ticks) {
        Tracked tracked = tracked(player, ability);
        long now = now(player);
        if (!tracked.timer.extendActive(now, ticks)) {
            return false;
        }
        tracked.activeTicks += ticks;
        changed(player, ability, tracked, now);
        return true;
    }

    /**
     * Takes {@code ticks} off a cooldown in progress (Deep Dweller). Small steps happen often, so
     * the client is only told when {@code tellClient} is true. Returns false if not on cooldown.
     */
    public boolean shortenCooldown(ServerPlayer player, SuperAbility ability, long ticks, boolean tellClient) {
        Tracked tracked = tracked(player, ability);
        long now = now(player);
        if (!tracked.timer.shortenCooldown(now, ticks)) {
            return false;
        }
        if (tellClient) {
            changed(player, ability, tracked, now);
        }
        return true;
    }

    /** The break speed boost from the player's active abilities, as a {@link BreakSpeedBoost}. */
    public float breakSpeedMultiplier(ServerPlayer player, BlockState state) {
        float multiplier = 1;
        for (SuperAbility ability : abilities) {
            if (isActive(player, ability)) {
                multiplier *= ability.breakSpeedMultiplier(state);
            }
        }
        return multiplier;
    }

    /** Every server tick: notices abilities that just ended, cooldowns that just ran out, and readies that lapsed. */
    public void tick(MinecraftServer server) {
        long now = server.getTickCount();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            Map<String, Tracked> mine = timers.get(player.getUUID());
            if (mine == null) {
                continue;
            }
            for (SuperAbility ability : abilities) {
                Tracked tracked = mine.get(ability.id());
                if (tracked == null) {
                    continue;
                }
                AbilityPhase ended = tracked.lastPhase;
                if (tracked.timer.phase(now) != ended) {
                    changed(player, ability, tracked, now);
                    onPhaseEnded(player, ability, ended);
                }
            }
        }
    }

    private void onPhaseEnded(ServerPlayer player, SuperAbility ability, AbilityPhase ended) {
        switch (ended) {
            case ACTIVE -> {
                ability.end(player);
                feedback.woreOff(player, ability);
            }
            case COOLDOWN -> feedback.refreshed(player, ability);
            case READIED -> feedback.lowered(player, ability);
            case READY -> {
            }
        }
    }

    /**
     * Remembers the new phase and tells the status listener (and so the client). While active or
     * cooling down it sends that activation's real lengths; otherwise what an activation now would get.
     */
    private void changed(ServerPlayer player, SuperAbility ability, Tracked tracked, long now) {
        tracked.lastPhase = tracked.timer.phase(now);
        boolean running = tracked.lastPhase == AbilityPhase.ACTIVE || tracked.lastPhase == AbilityPhase.COOLDOWN;
        long active = running ? tracked.activeTicks
                : tunedActiveTicks(player, ability, levels.level(player, ability.skill()));
        long cooldown = running ? tracked.cooldownTicks : tunedCooldownTicks(player, ability);
        status.onStatus(player, ability, tracked.lastPhase, tracked.timer.ticksLeft(now), active, cooldown);
    }

    private long tunedActiveTicks(ServerPlayer player, SuperAbility ability, int level) {
        return AbilityTimings.durationTicks(level) + tuning.extraActiveTicks(player, ability);
    }

    private long tunedCooldownTicks(ServerPlayer player, SuperAbility ability) {
        return Math.round(AbilityTimings.baseCooldownTicks() * tuning.cooldownMultiplier(player, ability));
    }

    /**
     * The player is leaving: returns each ability's ticks until ready and its full cooldown, so
     * they can be saved on the player, then forgets them. An ability still running ends now; the
     * rest of its run counts toward the wait, so leaving mid-ability skips nothing.
     */
    public Map<String, SavedCooldown> saveAndForget(ServerPlayer player) {
        Map<String, Tracked> mine = timers.remove(player.getUUID());
        Map<String, SavedCooldown> saved = new HashMap<>();
        if (mine == null) {
            return saved;
        }
        long now = now(player);
        for (SuperAbility ability : abilities) {
            Tracked tracked = mine.get(ability.id());
            if (tracked == null) {
                continue;
            }
            if (tracked.timer.phase(now) == AbilityPhase.ACTIVE) {
                ability.end(player);
            }
            long left = tracked.timer.ticksUntilReady(now);
            if (left > 0) {
                saved.put(ability.id(), new SavedCooldown(left, tracked.cooldownTicks));
            }
        }
        return saved;
    }

    /** A rejoining player's saved cooldown: puts it back and tells their client. */
    public void restore(ServerPlayer player, String abilityId, long ticksLeft, long fullCooldown) {
        for (SuperAbility ability : abilities) {
            if (ability.id().equals(abilityId)) {
                Tracked tracked = tracked(player, ability);
                long now = now(player);
                tracked.timer.restoreCooldown(now, ticksLeft);
                tracked.activeTicks = 0;
                tracked.cooldownTicks = Math.max(fullCooldown, ticksLeft);
                changed(player, ability, tracked, now);
            }
        }
    }

    private Optional<SuperAbility> abilityForHeldTool(ServerPlayer player) {
        for (SuperAbility ability : abilities) {
            if (ability.isTool(player.getMainHandItem())) {
                return Optional.of(ability);
            }
        }
        return Optional.empty();
    }

    private Tracked tracked(ServerPlayer player, SuperAbility ability) {
        return timers.computeIfAbsent(player.getUUID(), uuid -> new HashMap<>())
                .computeIfAbsent(ability.id(), id -> new Tracked());
    }

    private static long now(ServerPlayer player) {
        return player.level().getServer().getTickCount();
    }
}
