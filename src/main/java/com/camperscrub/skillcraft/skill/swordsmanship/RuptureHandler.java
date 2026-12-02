package com.camperscrub.skillcraft.skill.swordsmanship;

import com.camperscrub.skillcraft.ability.AbilityService;
import com.camperscrub.skillcraft.ability.SuperAbility;
import com.camperscrub.skillcraft.SkillCraft;
import com.camperscrub.skillcraft.event.DamageAfterArmorCallback;
import com.camperscrub.skillcraft.tree.TreeService;
import com.camperscrub.skillcraft.proc.ProcKey;
import com.camperscrub.skillcraft.proc.ProcRoller;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.xp.SkillLevels;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalEntityTypeTags;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;

import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Swordsmanship's bleeds. Outside Serrated Strikes, sword hits have Rupture's chance to start a
 * passive bleed. While it's active, every hit adds an ability bleed with Hemorrhage's bonus
 * damage, stacking up to the max, the player's bleed damage heals them, and a mob that dies
 * carrying their bleed passes it on to nearby enemies.
 *
 * <p>The Swordsmanship tree's bleed nodes live here too: Deep Cuts (chance), Open Wounds
 * (damage), Lingering Wounds (length), Thin Blood (bleeding targets take more damage), Wide Spread
 * (spread targets and reach), Crippling Cuts (bleeding targets are slowed) and Exsanguinate (a
 * tick finishes off a weak mob).
 */
public final class RuptureHandler {

    private static final ProcKey PROC = ProcKey.of("rupture");

    /** How far a dying mob's bleed reaches, in blocks. */
    private static final double SPREAD_RADIUS = 4;

    private static final Identifier CRIPPLED = SkillCraft.id("crippling_cuts");

    private final SkillLevels levels;
    private final ProcRoller procs;
    private final AbilityService abilities;
    private final SuperAbility serratedStrikes;
    private final TreeService trees;
    private final Bleeds<LivingEntity> bleeds = new Bleeds<>();
    /** Targets currently slowed by Crippling Cuts. Server thread only. */
    private final Set<LivingEntity> crippled = new HashSet<>();
    /** True while Whirlwind is hitting, so each of its hits starts a bleed for certain. */
    private boolean guaranteed;

    public RuptureHandler(SkillLevels levels, ProcRoller procs, AbilityService abilities, SuperAbility serratedStrikes,
                          TreeService trees) {
        this.levels = levels;
        this.procs = procs;
        this.abilities = abilities;
        this.serratedStrikes = serratedStrikes;
        this.trees = trees;
    }

    /** Runs {@code hits} with Rupture guaranteed on every sword hit in it (Whirlwind). */
    public void withGuaranteedRupture(Runnable hits) {
        guaranteed = true;
        try {
            hits.run();
        } finally {
            guaranteed = false;
        }
    }

    public void register() {
        // AFTER_DAMAGE only fires for hits that didn't kill, which is exactly when a bleed makes sense.
        ServerLivingEntityEvents.AFTER_DAMAGE.register(this::onDamaged);
        ServerTickEvents.END_SERVER_TICK.register(this::tick);
        ServerLivingEntityEvents.AFTER_DEATH.register(this::onDeath);
        DamageAfterArmorCallback.EVENT.register(this::thinBlood);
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
        long duration = bleedDuration(player);
        if (!pvp) {
            damage *= openWounds(player); // players keep the low base damage so bleeds stay fair in PvP
        }

        if (abilities.isActive(player, serratedStrikes)) {
            // Guaranteed Rupture. Players keep the low base damage so stacked bleeds stay fair in PvP.
            double boosted = pvp ? damage : damage * (1 + Hemorrhage.bonusDamage(level));
            bleeds.applyAbility(target, player.getUUID(), boosted, maxStacks, duration, now);
        } else if (guaranteed || procs.roll(player.getUUID(), PROC, ruptureChance(player, level))) {
            bleeds.applyPassive(target, player.getUUID(), damage, maxStacks, duration, now);
        }
    }

    /** Rupture's chance plus Deep Cuts. */
    private double ruptureChance(ServerPlayer player, int level) {
        return Rupture.chance(level)
                + trees.rank(player, Skill.SWORDSMANSHIP, SwordsmanshipNodes.DEEP_CUTS) * SwordsmanshipNodes.deepCutsChance();
    }

    /** Open Wounds' multiplier on bleed damage against mobs. */
    private double openWounds(ServerPlayer player) {
        return 1 + trees.rank(player, Skill.SWORDSMANSHIP, SwordsmanshipNodes.OPEN_WOUNDS)
                * SwordsmanshipNodes.openWoundsDamage();
    }

    private long bleedDuration(ServerPlayer player) {
        return SwordsmanshipNodes.bleedDuration(
                trees.rank(player, Skill.SWORDSMANSHIP, SwordsmanshipNodes.LINGERING_WOUNDS) > 0);
    }

    /** Thin Blood: a target bleeding from a player who owns it takes 10% more damage from everything. */
    private float thinBlood(LivingEntity target, DamageSource source, float damage) {
        if (!(target.level() instanceof ServerLevel level) || !bleeds.isBleeding(target)) {
            return damage;
        }
        for (UUID ownerId : bleeds.owners(target)) {
            ServerPlayer owner = level.getServer().getPlayerList().getPlayer(ownerId);
            if (owner != null && trees.rank(owner, Skill.SWORDSMANSHIP, SwordsmanshipNodes.THIN_BLOOD) > 0) {
                return damage * (float) (1 + SwordsmanshipNodes.thinBloodDamage());
            }
        }
        return damage;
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
            exsanguinate(target, owner);
            if (!target.isAlive()) {
                bleeds.remove(target);
            }
        }
        if (server.getTickCount() % Rupture.TICK_INTERVAL == 0) {
            updateCrippled(server);
        }
    }

    /**
     * Exsanguinate: once a bleed tick leaves a mob below 15% health, it's finished off as the
     * owner's kill. Never players or bosses.
     */
    private void exsanguinate(LivingEntity target, ServerPlayer owner) {
        if (!target.isAlive() || target instanceof Player || target.typeHolder().is(ConventionalEntityTypeTags.BOSSES)
                || target.getHealth() >= target.getMaxHealth() * SwordsmanshipNodes.exsanguinateHealth()
                || !trees.hasCapstone(owner, Skill.SWORDSMANSHIP, SwordsmanshipNodes.EXSANGUINATE)) {
            return;
        }
        RuptureDamage.deal(target, owner, target.getHealth() + target.getAbsorptionAmount() + 1);
    }

    /** Crippling Cuts: targets bleeding from a player who has it move 20% slower until the bleeds end. */
    private void updateCrippled(MinecraftServer server) {
        Set<LivingEntity> shouldBe = new HashSet<>();
        for (LivingEntity target : bleeds.targets()) {
            for (UUID ownerId : bleeds.owners(target)) {
                ServerPlayer owner = server.getPlayerList().getPlayer(ownerId);
                if (owner != null && trees.hasCapstone(owner, Skill.SWORDSMANSHIP, SwordsmanshipNodes.CRIPPLING_CUTS)) {
                    shouldBe.add(target);
                    break;
                }
            }
        }
        for (LivingEntity target : shouldBe) {
            AttributeInstance speed = target.getAttribute(Attributes.MOVEMENT_SPEED);
            if (speed != null && !speed.hasModifier(CRIPPLED)) {
                // Built each time so a config reload applies to the next target slowed.
                speed.addTransientModifier(new AttributeModifier(CRIPPLED,
                        -SwordsmanshipNodes.cripplingCutsSlow(), AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            }
        }
        for (LivingEntity target : crippled) {
            AttributeInstance speed = target.getAttribute(Attributes.MOVEMENT_SPEED);
            if (!shouldBe.contains(target) && speed != null) {
                speed.removeModifier(CRIPPLED);
            }
        }
        crippled.clear();
        crippled.addAll(shouldBe);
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
     * One ability bleed, with {@code timeLeft} on it, for each enemy in reach (4 blocks, plus Wide
     * Spread), up to Hemorrhage's spread count (plus Wide Spread). Mobs with the fewest bleeds go first, so a spread starts new bleeds before it
     * tops up old ones; distance breaks ties.
     */
    private void spread(ServerLevel level, LivingEntity dying, ServerPlayer owner, long timeLeft, long now) {
        int swords = levels.level(owner, Skill.SWORDSMANSHIP);
        double damage = Rupture.mobTickDamage(swords) * (1 + Hemorrhage.bonusDamage(swords)) * openWounds(owner);
        int wideSpread = trees.rank(owner, Skill.SWORDSMANSHIP, SwordsmanshipNodes.WIDE_SPREAD);
        double radius = SPREAD_RADIUS + wideSpread * SwordsmanshipNodes.wideSpreadReach();
        level.getEntitiesOfClass(LivingEntity.class, dying.getBoundingBox().inflate(radius),
                        nearby -> nearby != dying && nearby instanceof Enemy && nearby.isAlive()
                                && nearby.distanceToSqr(dying) <= radius * radius)
                .stream()
                .sorted(Comparator.<LivingEntity>comparingInt(bleeds::count)
                        .thenComparingDouble(nearby -> nearby.distanceToSqr(dying)))
                .limit(Hemorrhage.spreadTargets(swords) + (long) wideSpread * SwordsmanshipNodes.wideSpreadTargets())
                .forEach(nearby -> {
                    bleeds.applyAbility(nearby, owner.getUUID(), damage, Hemorrhage.maxStacks(swords), timeLeft, now,
                            BloodArc.FLIGHT_TICKS);
                    BloodArc.fling(level, dying, nearby);
                });
    }
}