package com.camperscrub.skillcraft.skill.swordsmanship;

import com.camperscrub.skillcraft.event.DamageAfterArmorCallback;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.tree.TreeService;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Swordsmanship's damage nodes that look at the target, applied to sword hits:
 * <ul>
 *   <li><b>Executioner</b>: +5% damage per rank against targets below 30% health.</li>
 *   <li><b>Riposte</b>: +15% damage against a mob that hit you in the last 5 seconds.</li>
 *   <li><b>Lunge</b>: +2 damage against targets above 80% health.</li>
 * </ul>
 * They're applied once armour has reduced the hit (the same hook as Stab), so Lunge's +2 isn't
 * reduced by armour either. Register this before Stab, so the percentages don't multiply Stab.
 */
public final class DuelistPerks {

    private final TreeService trees;
    /** Player → (attacker → the server tick it last hit them). Server thread only. */
    private final Map<UUID, Map<UUID, Long>> hitBy = new HashMap<>();
    private long now;

    public DuelistPerks(TreeService trees) {
        this.trees = trees;
    }

    public void register() {
        ServerLivingEntityEvents.AFTER_DAMAGE.register(this::rememberAttacker);
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            hitBy.remove(handler.getPlayer().getUUID());
            CritPerks.forget(handler.getPlayer().getUUID());
        });
        DamageAfterArmorCallback.EVENT.register(this::modify);
    }

    /** Riposte: remembers which mobs hit each player, and when. */
    private void rememberAttacker(LivingEntity target, DamageSource source, float baseDamage, float damageTaken,
                                  boolean blocked) {
        if (target instanceof ServerPlayer player && source.getEntity() instanceof LivingEntity attacker
                && attacker != player) {
            long tick = player.level().getServer().getTickCount();
            hitBy.computeIfAbsent(player.getUUID(), id -> new HashMap<>()).put(attacker.getUUID(), tick);
        }
    }

    private float modify(LivingEntity target, DamageSource source, float damage) {
        return SwordAttack.attacker(source).map(player -> {
            now = player.level().getServer().getTickCount();
            float health = target.getHealth();
            float max = target.getMaxHealth();
            double multiplier = 1;
            int executioner = trees.rank(player, Skill.SWORDSMANSHIP, SwordsmanshipNodes.EXECUTIONER);
            if (executioner > 0 && health < max * SwordsmanshipNodes.executionerHealth()) {
                multiplier += executioner * SwordsmanshipNodes.executionerDamage();
            }
            if (trees.rank(player, Skill.SWORDSMANSHIP, SwordsmanshipNodes.RIPOSTE) > 0 && hitMeRecently(player, target)) {
                multiplier += SwordsmanshipNodes.riposteDamage();
            }
            float result = damage * (float) multiplier;
            if (trees.rank(player, Skill.SWORDSMANSHIP, SwordsmanshipNodes.LUNGE) > 0
                    && health > max * SwordsmanshipNodes.lungeHealth()) {
                result += (float) SwordsmanshipNodes.lungeDamage();
            }
            return result;
        }).orElse(damage);
    }

    private boolean hitMeRecently(ServerPlayer player, LivingEntity target) {
        Map<UUID, Long> attackers = hitBy.get(player.getUUID());
        Long at = attackers == null ? null : attackers.get(target.getUUID());
        return at != null && now - at <= SwordsmanshipNodes.riposteWindowTicks();
    }
}
