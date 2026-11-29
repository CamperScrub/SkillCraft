package com.camperscrub.skillcraft.skill.swordsmanship;

import com.camperscrub.skillcraft.ability.AbilityService;
import com.camperscrub.skillcraft.ability.SuperAbility;
import com.camperscrub.skillcraft.proc.ProcKey;
import com.camperscrub.skillcraft.proc.ProcRoller;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.xp.SkillLevels;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;

import java.util.Comparator;
import java.util.UUID;

/**
 * Swordsmanship's bleeds. Outside Serrated Strikes, sword hits have Rupture's chance to start a
 * passive bleed. While it's active, every hit adds an ability bleed with Hemorrhage's bonus
 * damage, stacking up to the max, the player's bleed damage heals them, and a mob that dies
 * carrying their bleed passes it on to nearby enemies.
 */
public final class RuptureHandler {

    private static final ProcKey PROC = ProcKey.of("rupture");

    /** How far a dying mob's bleed reaches, in blocks. */
    private static final double SPREAD_RADIUS = 4;

    private final SkillLevels levels;
    private final ProcRoller procs;
    private final AbilityService abilities;
    private final SuperAbility serratedStrikes;
    private final Bleeds<LivingEntity> bleeds = new Bleeds<>();

    public RuptureHandler(SkillLevels levels, ProcRoller procs, AbilityService abilities, SuperAbility serratedStrikes) {
        this.levels = levels;
        this.procs = procs;
        this.abilities = abilities;
        this.serratedStrikes = serratedStrikes;
    }

    public void register() {
        // AFTER_DAMAGE only fires for hits that didn't kill, which is exactly when a bleed makes sense.
        ServerLivingEntityEvents.AFTER_DAMAGE.register(this::onDamaged);
        ServerTickEvents.END_SERVER_TICK.register(this::tick);
        ServerLivingEntityEvents.AFTER_DEATH.register(this::onDeath);
    }

    private void onDamaged(LivingEntity target, DamageSource source, float baseDamage, float damageTaken, boolean blocked) {
        if (blocked || damageTaken <= 0 || !target.isAlive()) {
            return;
        }
        SwordAttack.attacker(source).ifPresent(player -> bleed(player, target));
    }

    private void bleed(ServerPlayer player, LivingEntity target) {
        int level = levels.level(player, Skill.SWORDSMANSHIP);
        long now = player.level().getServer().getTickCount();
        boolean pvp = target instanceof Player;
        double damage = pvp ? Rupture.playerTickDamage(level) : Rupture.mobTickDamage(level);
        int maxStacks = Hemorrhage.maxStacks(level);

        if (abilities.isActive(player, serratedStrikes)) {
            // Guaranteed Rupture. Players keep the low base damage so stacked bleeds stay fair in PvP.
            double boosted = pvp ? damage : damage * (1 + Hemorrhage.bonusDamage(level));
            bleeds.applyAbility(target, player.getUUID(), boosted, maxStacks, Rupture.DURATION_TICKS, now);
        } else if (procs.roll(player.getUUID(), PROC, Rupture.chance(level))) {
            bleeds.applyPassive(target, player.getUUID(), damage, maxStacks, now);
        }
    }

    private void tick(MinecraftServer server) {
        for (Bleeds.BleedTick<LivingEntity> tick : bleeds.tick(server.getTickCount())) {
            LivingEntity target = tick.target();
            ServerPlayer owner = server.getPlayerList().getPlayer(tick.owner());
            if (owner == null || target.isRemoved() || !target.isAlive()) {
                bleeds.remove(target); // owner logged off, or the target died or unloaded
                continue;
            }
            float healthBefore = target.getHealth();
            RuptureDamage.deal(target, owner, (float) tick.damage());
            heal(owner, healthBefore - target.getHealth());
            if (!target.isAlive()) {
                bleeds.remove(target);
            }
        }
    }

    /** Hemorrhage's healing: a share of the health the bleed actually removed, only while the ability is on. */
    private void heal(ServerPlayer owner, float healthRemoved) {
        if (healthRemoved > 0 && abilities.isActive(owner, serratedStrikes)) {
            owner.heal(healthRemoved * (float) Hemorrhage.healShare(levels.level(owner, Skill.SWORDSMANSHIP)));
        }
    }

    /**
     * A mob carrying bleeds died, from any cause. For every owner whose Serrated Strikes is still
     * active, its bleed spreads to nearby enemies. Then the dead mob's bleeds are dropped.
     */
    private void onDeath(LivingEntity dying, DamageSource source) {
        if (!(dying.level() instanceof ServerLevel level)) {
            return;
        }
        long now = level.getServer().getTickCount();
        for (UUID ownerId : bleeds.owners(dying)) {
            ServerPlayer owner = level.getServer().getPlayerList().getPlayer(ownerId);
            long timeLeft = bleeds.longestTimeLeft(dying, ownerId, now);
            if (owner != null && timeLeft > 0 && abilities.isActive(owner, serratedStrikes)) {
                spread(level, dying, owner, timeLeft, now);
            }
        }
        bleeds.remove(dying);
    }

    /**
     * One ability bleed, with {@code timeLeft} on it, for each enemy in reach, up to Hemorrhage's
     * spread count. Mobs with the fewest bleeds go first, so a spread starts new bleeds before it
     * tops up old ones; distance breaks ties.
     */
    private void spread(ServerLevel level, LivingEntity dying, ServerPlayer owner, long timeLeft, long now) {
        int swords = levels.level(owner, Skill.SWORDSMANSHIP);
        double damage = Rupture.mobTickDamage(swords) * (1 + Hemorrhage.bonusDamage(swords));
        level.getEntitiesOfClass(LivingEntity.class, dying.getBoundingBox().inflate(SPREAD_RADIUS),
                        nearby -> nearby != dying && nearby instanceof Enemy && nearby.isAlive()
                                && nearby.distanceToSqr(dying) <= SPREAD_RADIUS * SPREAD_RADIUS)
                .stream()
                .sorted(Comparator.<LivingEntity>comparingInt(bleeds::count)
                        .thenComparingDouble(nearby -> nearby.distanceToSqr(dying)))
                .limit(Hemorrhage.spreadTargets(swords))
                .forEach(nearby -> {
                    bleeds.applyAbility(nearby, owner.getUUID(), damage, Hemorrhage.maxStacks(swords), timeLeft, now,
                            BloodArc.FLIGHT_TICKS);
                    BloodArc.fling(level, dying, nearby);
                });
    }
}