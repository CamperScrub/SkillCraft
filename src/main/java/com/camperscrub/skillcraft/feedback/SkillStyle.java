package com.camperscrub.skillcraft.feedback;

import com.camperscrub.skillcraft.skill.Skill;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** How each skill looks in text: its name in bold, in its UI colour from {@link SkillPalette}. */
public final class SkillStyle {

    private SkillStyle() {
    }

    /** The skill's name in bold, in its light UI colour (readable on dark backgrounds). */
    public static MutableComponent name(Skill skill) {
        return Component.translatable(skill.translationKey())
                .withStyle(ChatFormatting.BOLD)
                .withColor(SkillPalette.of(skill).light());
    }

    /** The skill's main colour as 0xRRGGBB (fireworks, bars). */
    public static int rgb(Skill skill) {
        return SkillPalette.of(skill).fill();
    }
}
