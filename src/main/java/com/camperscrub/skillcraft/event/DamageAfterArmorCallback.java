package com.camperscrub.skillcraft.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

/**
 * Fired on the server once armour has reduced a hit, before enchantments, Resistance and
 * absorption. Each listener can change the damage. Anything added here isn't reduced by armour.
 */
public interface DamageAfterArmorCallback {

    Event<DamageAfterArmorCallback> EVENT = EventFactory.createArrayBacked(DamageAfterArmorCallback.class,
            listeners -> (target, source, damage) -> {
                float result = damage;
                for (DamageAfterArmorCallback listener : listeners) {
                    result = listener.modify(target, source, result);
                }
                return result;
            });

    /** Returns the new damage; return {@code damage} unchanged to leave the hit alone. */
    float modify(LivingEntity target, DamageSource source, float damage);
}