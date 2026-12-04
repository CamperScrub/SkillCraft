package com.camperscrub.skillcraft.feedback;

import com.camperscrub.skillcraft.skill.Skill;

/**
 * Each skill's UI colours from the mockups, as 0xRRGGBB: the bar fill, a light shade for
 * highlights and text, and a dark track. Chat keeps {@link SkillStyle}'s colours.
 */
public record SkillPalette(int fill, int light, int track) {

    public static SkillPalette of(Skill skill) {
        return switch (skill) {
            case MINING -> new SkillPalette(0x3D7EE0, 0x8CB7F5, 0x1B2A4A);
            case WOODCUTTING -> new SkillPalette(0x4FBF3A, 0xA7DF9C, 0x183911);
            case EXCAVATION -> new SkillPalette(0xE6C53A, 0xF2E29C, 0x453B11);
            case HERBALISM -> new SkillPalette(0x3FB68B, 0xA0E0CB, 0x113B2D);
            case SWORDSMANSHIP -> new SkillPalette(0xD64545, 0xEAA2A2, 0x401515);
        };
    }

    /** The fill's darker bottom row. */
    public int shade() {
        return darken(fill, 0.7);
    }

    /** The dark edge around the track. */
    public int trackEdge() {
        return darken(track, 0.5);
    }

    /** Each channel of {@code rgb} times {@code factor} (0 to 1), rounded. */
    public static int darken(int rgb, double factor) {
        int red = (int) Math.round(((rgb >> 16) & 0xFF) * factor);
        int green = (int) Math.round(((rgb >> 8) & 0xFF) * factor);
        int blue = (int) Math.round((rgb & 0xFF) * factor);
        return (red << 16) | (green << 8) | blue;
    }
}
