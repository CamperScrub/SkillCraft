package com.camperscrub.skillcraft.skill.swordsmanship;

import com.camperscrub.skillcraft.ability.AbilityService;
import com.camperscrub.skillcraft.ability.SuperAbility;
import com.camperscrub.skillcraft.perk.AbilityExtender;
import com.camperscrub.skillcraft.tree.TreeService;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;

/**
 * Swordsmanship's Bloodrush node (an either/or with Whirlwind): each sword hit during Serrated
 * Strikes adds half a second to it, up to 10 extra seconds per activation. Killing blows count.
 */
public final class Bloodrush {

    private final AbilityExtender extender;

    public Bloodrush(AbilityService abilities, SuperAbility serratedStrikes, TreeService trees) {
        this.extender = new AbilityExtender(abilities, serratedStrikes, trees, SwordsmanshipNodes.BLOODRUSH,
                SwordsmanshipNodes.BLOODRUSH_TICKS_PER_HIT, SwordsmanshipNodes.BLOODRUSH_MAX_TICKS);
    }

    public void register() {
        ServerLivingEntityEvents.AFTER_DAMAGE.register((target, source, base, taken, blocked) -> {
            if (!blocked && taken > 0) {
                SwordAttack.attacker(source).ifPresent(extender::extend);
            }
        });
        // AFTER_DAMAGE skips the hit that kills, so count killing blows here.
        ServerLivingEntityEvents.AFTER_DEATH.register((dying, source) ->
                SwordAttack.attacker(source).ifPresent(extender::extend));
    }
}
