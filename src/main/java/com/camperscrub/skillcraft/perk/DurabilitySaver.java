package com.camperscrub.skillcraft.perk;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** Something that sometimes stops a tool losing durability, like Unbreaking. */
@FunctionalInterface
public interface DurabilitySaver {

    /** The chance (0 to 1) that each point of damage to {@code stack} is skipped. 0 if it doesn't apply. */
    double saveChance(ServerPlayer player, ItemStack stack);
}
