package com.camperscrub.skillcraft.skill.swordsmanship;

import com.camperscrub.skillcraft.proc.ProcKey;
import com.camperscrub.skillcraft.proc.ProcRoller;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.xp.SkillLevels;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * Swordsmanship's level 0 passive. Sword hits that land have a chance to start a bleed; bleeds
 * tick every half second for 5 seconds.
 */
public final class RuptureHandler {

    private static final ProcKey PROC = ProcKey.of("rupture");

    private final SkillLevels levels;
    private final ProcRoller procs;
    private final Bleeds<LivingEntity> bleeds = new Bleeds<>();

    public RuptureHandler(SkillLevels levels, ProcRoller procs) {
        this.levels = levels;
        this.procs = procs;
    }

    public void register() {
        // AFTER_DAMAGE only fires for hits that didn't kill, which is exactly when a bleed makes sense.
        ServerLivingEntityEvents.AFTER_DAMAGE.register(this::onDamaged);
        ServerTickEvents.END_SERVER_TICK.register(this::tick);
    }

    private void onDamaged(LivingEntity target, DamageSource source, float baseDamage, float damageTaken, boolean blocked) {
        if (blocked || damageTaken <= 0 || !target.isAlive()) {
            return;
        }
        SwordAttack.attacker(source).ifPresent(player -> {
            int level = levels.level(player, Skill.SWORDSMANSHIP);
            if (!procs.roll(player.getUUID(), PROC, Rupture.chance(level))) {
                return;
            }
            double damage = target instanceof Player ? Rupture.playerTickDamage(level) : Rupture.mobTickDamage(level);
            bleeds.applyPassive(target, player.getUUID(), damage, player.level().getServer().getTickCount());
        });
    }

    private void tick(MinecraftServer server) {
        for (Bleeds.BleedTick<LivingEntity> tick : bleeds.tick(server.getTickCount())) {
            LivingEntity target = tick.target();
            ServerPlayer owner = server.getPlayerList().getPlayer(tick.owner());
            if (owner == null || target.isRemoved() || !target.isAlive()) {
                bleeds.remove(target); // owner logged off, or the target died or unloaded
                continue;
            }
            RuptureDamage.deal(target, owner, (float) tick.damage());
            if (!target.isAlive()) {
                bleeds.remove(target);
            }
        }
    }
}