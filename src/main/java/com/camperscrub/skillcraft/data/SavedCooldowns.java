package com.camperscrub.skillcraft.data;

import com.camperscrub.skillcraft.ability.AbilityService;
import com.camperscrub.skillcraft.perk.KeyActive;
import com.camperscrub.skillcraft.perk.KeyActiveInfo;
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
 * <p>Saved as {@code "ability.<id>": [left, full cooldown]} and
 * {@code "active.<skill>:<node>": [left, 0]}. Older saves named actives by node id alone
 * ({@code "active.detonate"}); those are still read, which is safe because the four actives'
 * ids are all different.
 */
public final class SavedCooldowns {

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
        abilities.saveAndForget(player).forEach((id, cooldown) ->
                saved.put(ABILITY + id, List.of(cooldown.ticksLeft(), cooldown.fullCooldown())));
        long now = player.level().getServer().getTickCount();
        for (KeyActive active : actives) {
            long left = active.cooldownTicksLeft(player, now);
            if (left > 0) {
                saved.put(activeName(active.info()), List.of(left, 0L));
            }
            active.forget(player);
        }
        if (saved.isEmpty()) {
            player.removeAttached(SkillAttachments.SAVED_COOLDOWNS);
        } else {
            player.setAttached(SkillAttachments.SAVED_COOLDOWNS, saved);
        }
    }

    private static void restore(ServerPlayer player, AbilityService abilities, List<KeyActive> actives) {
        Map<String, List<Long>> saved = player.removeAttached(SkillAttachments.SAVED_COOLDOWNS);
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
            } else {
                for (KeyActive active : actives) {
                    if (isSavedAs(active.info(), key)) {
                        active.restoreCooldown(player, now, left);
                    }
                }
            }
        });
    }

    /** The name an active's cooldown is saved under: "active.mining:detonate". Pure logic. */
    static String activeName(KeyActiveInfo info) {
        return ACTIVE + info.key();
    }

    /** True if {@code savedName} is this active's cooldown, in today's format or the old one. Pure logic. */
    static boolean isSavedAs(KeyActiveInfo info, String savedName) {
        return savedName.equals(activeName(info)) || savedName.equals(ACTIVE + info.node().id());
    }
}
