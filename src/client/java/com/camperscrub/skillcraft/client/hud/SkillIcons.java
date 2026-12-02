package com.camperscrub.skillcraft.client.hud;

import com.camperscrub.skillcraft.skill.Skill;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.EnumMap;
import java.util.Map;

/** The item that stands for each skill in the UI. */
public final class SkillIcons {

    private static final Map<Skill, Item> ITEMS = Map.of(
            Skill.MINING, Items.IRON_PICKAXE,
            Skill.WOODCUTTING, Items.IRON_AXE,
            Skill.EXCAVATION, Items.IRON_SHOVEL,
            Skill.SWORDSMANSHIP, Items.IRON_SWORD);
    /** Built on first use: an ItemStack can't be made while the mod is still starting up. */
    private static final Map<Skill, ItemStack> ICONS = new EnumMap<>(Skill.class);

    private SkillIcons() {
    }

    public static ItemStack of(Skill skill) {
        return ICONS.computeIfAbsent(skill, key -> new ItemStack(ITEMS.get(key)));
    }
}
