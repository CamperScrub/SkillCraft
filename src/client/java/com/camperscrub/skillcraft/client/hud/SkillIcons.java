package com.camperscrub.skillcraft.client.hud;

import com.camperscrub.skillcraft.skill.Skill;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.EnumMap;
import java.util.Map;

/** The item that stands for each skill in the UI. */
public final class SkillIcons {

    private static final Map<Skill, ItemStack> ICONS = new EnumMap<>(Map.of(
            Skill.MINING, new ItemStack(Items.IRON_PICKAXE),
            Skill.WOODCUTTING, new ItemStack(Items.IRON_AXE),
            Skill.EXCAVATION, new ItemStack(Items.IRON_SHOVEL),
            Skill.SWORDSMANSHIP, new ItemStack(Items.IRON_SWORD)));

    private SkillIcons() {
    }

    public static ItemStack of(Skill skill) {
        return ICONS.get(skill);
    }
}
