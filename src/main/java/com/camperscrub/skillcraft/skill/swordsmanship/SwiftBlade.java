package com.camperscrub.skillcraft.skill.swordsmanship;

import com.camperscrub.skillcraft.SkillCraft;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.tree.TreeService;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * Swordsmanship's Swift Blade node: +3% attack speed per rank while holding a sword. It's a
 * temporary attribute modifier, checked a few times a second, so the vanilla attack cooldown
 * (and its indicator on the client) follows it exactly.
 */
public final class SwiftBlade {

    private static final Identifier ID = SkillCraft.id("swift_blade");
    private static final int EVERY_TICKS = 5;

    private final TreeService trees;

    public SwiftBlade(TreeService trees) {
        this.trees = trees;
    }

    public void register() {
        ServerTickEvents.END_SERVER_TICK.register(this::tick);
    }

    private void tick(MinecraftServer server) {
        if (server.getTickCount() % EVERY_TICKS != 0) {
            return;
        }
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            AttributeInstance speed = player.getAttribute(Attributes.ATTACK_SPEED);
            if (speed == null) {
                continue;
            }
            int rank = player.getMainHandItem().is(ItemTags.SWORDS)
                    ? trees.rank(player, Skill.SWORDSMANSHIP, SwordsmanshipNodes.SWIFT_BLADE) : 0;
            double bonus = rank * SwordsmanshipNodes.SWIFT_BLADE_SPEED;
            AttributeModifier current = speed.getModifier(ID);
            if (bonus == 0) {
                if (current != null) {
                    speed.removeModifier(ID);
                }
            } else if (current == null || current.amount() != bonus) {
                speed.addOrUpdateTransientModifier(
                        new AttributeModifier(ID, bonus, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
            }
        }
    }
}
