package com.camperscrub.skillcraft.client.hud;

import com.camperscrub.skillcraft.skill.Skill;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.EnumMap;
import java.util.Map;

/** The item that stands for each skill in the UI. */
public final class SkillIcons {

    /** Each skill's icon: the iron version of its tool. */
    private static final Map<Skill, Item> ITEMS = Map.of(
            Skill.MINING, Items.IRON_PICKAXE,
            Skill.WOODCUTTING, Items.IRON_AXE,
            Skill.EXCAVATION, Items.IRON_SHOVEL,
            Skill.HERBALISM, Items.IRON_HOE,
            Skill.SWORDSMANSHIP, Items.IRON_SWORD);
    /** Each skill's V perk icon: the wooden version of its tool, so it reads apart from the skill's own. */
    private static final Map<Skill, Item> PERK_ITEMS = Map.of(
            Skill.MINING, Items.WOODEN_PICKAXE,
            Skill.WOODCUTTING, Items.WOODEN_AXE,
            Skill.EXCAVATION, Items.WOODEN_SHOVEL,
            Skill.HERBALISM, Items.WOODEN_HOE,
            Skill.SWORDSMANSHIP, Items.WOODEN_SWORD);
    /** Built on first use: an ItemStack can't be made while the mod is still starting up. */
    private static final Map<Skill, ItemStack> ICONS = new EnumMap<>(Skill.class);
    private static final Map<Skill, ItemStack> PERK_ICONS = new EnumMap<>(Skill.class);

    private SkillIcons() {
    }

    public static ItemStack of(Skill skill) {
        return ICONS.computeIfAbsent(skill, key -> new ItemStack(ITEMS.get(key)));
    }

    public static ItemStack perkOf(Skill skill) {
        return PERK_ICONS.computeIfAbsent(skill, key -> new ItemStack(PERK_ITEMS.get(key)));
    }
}
