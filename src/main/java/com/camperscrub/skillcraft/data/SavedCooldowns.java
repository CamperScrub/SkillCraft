package com.camperscrub.skillcraft.data;

import com.camperscrub.skillcraft.SkillCraft;
import com.camperscrub.skillcraft.ability.AbilityService;
import com.camperscrub.skillcraft.perk.KeyActive;
import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Keeps super ability and V perk cooldowns across leaving and rejoining, and across server
 * restarts. Cooldowns run on the server's tick count, which starts again at 0 each time the
 * server starts, so they're saved on the player as ticks left when they leave, and put back
 * when they join. Time spent offline doesn't count.
 *
 * <p>Saved as {@code "ability.<id>": [left, full cooldown]} and {@code "active.<node>": [left, 0]}.
 */
public final class SavedCooldowns {

    public static final AttachmentType<Map<String, List<Long>>> SAVED = AttachmentRegistry.create(
            SkillCraft.id("saved_cooldowns"),
            builder -> builder.persistent(Codec.unboundedMap(Codec.STRING, Codec.LONG.listOf())));

    private static final String ABILITY = "ability.";
    private static final String ACTIVE = "active.";

    private SavedCooldowns() {
    }

    /**
     * Call before registering anything else that sends cooldowns on join, so the restored
     * values are in place when they're sent.
     */
    public static void register(AbilityService abilities, List<KeyActive> actives) {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> restore(handler.getPlayer(), abilities, actives));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> save(handler.getPlayer(), abilities, actives));
    }

    private static void save(ServerPlayer player, AbilityService abilities, List<KeyActive> actives) {
        Map<String, List<Long>> saved = new HashMap<>();
        abilities.saveAndForget(player).forEach((id, values) -> saved.put(ABILITY + id, List.of(values[0], values[1])));
        long now = player.level().getServer().getTickCount();
        for (KeyActive active : actives) {
            long left = active.cooldownTicksLeft(player, now);
            if (left > 0) {
                saved.put(ACTIVE + active.info().node(), List.of(left, 0L));
            }
            active.forget(player);
        }
        if (saved.isEmpty()) {
            player.removeAttached(SAVED);
        } else {
            player.setAttached(SAVED, saved);
        }
    }

    private static void restore(ServerPlayer player, AbilityService abilities, List<KeyActive> actives) {
        Map<String, List<Long>> saved = player.removeAttached(SAVED);
        if (saved == null) {
            return;
        }
        long now = player.level().getServer().getTickCount();
        saved.forEach((key, values) -> {
            if (values.isEmpty() || values.get(0) <= 0) {
                return;
            }
            long left = values.get(0);
            if (key.startsWith(ABILITY)) {
                abilities.restore(player, key.substring(ABILITY.length()), left, values.size() > 1 ? values.get(1) : left);
            } else if (key.startsWith(ACTIVE)) {
                String node = key.substring(ACTIVE.length());
                for (KeyActive active : actives) {
                    if (active.info().node().equals(node)) {
                        active.restoreCooldown(player, now, left);
                    }
                }
            }
        });
    }
}
