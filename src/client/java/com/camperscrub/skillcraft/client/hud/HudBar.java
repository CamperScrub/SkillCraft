package com.camperscrub.skillcraft.client.hud;

import com.camperscrub.skillcraft.feedback.SkillPalette;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** The HUD's progress bars, in the mockup's style: a dark track, then the fill with a light top row and a shaded bottom row. */
public final class HudBar {

    /** A bar's colours, each 0xRRGGBB. */
    public record Colours(int edge, int track, int fill, int light, int shade) {

        /** The cooldown bar: the same shape in greys. */
        public static final Colours GREY = new Colours(0x111111, 0x2A2A2A, 0x9A9A9A, 0xC8C8C8, 0x6C6C6C);

        public static Colours of(SkillPalette palette) {
            return new Colours(palette.trackEdge(), palette.track(), palette.fill(), palette.light(), palette.shade());
        }
    }

    private HudBar() {
    }

    /** A bar {@code fill} (0 to 1, clamped) full, at {@code alpha} (0–255). */
    public static void draw(GuiGraphicsExtractor graphics, int left, int top, int width, int height, float fill,
                            Colours colours, int alpha) {
        int right = left + width;
        int bottom = top + height;
        if (height >= 5) { // room for a 1-pixel edge around the track
            graphics.fill(left, top, right, bottom, argb(colours.edge(), alpha));
            graphics.fill(left + 1, top + 1, right - 1, bottom - 1, argb(colours.track(), alpha));
        } else {
            graphics.fill(left, top, right, bottom, argb(colours.track(), alpha));
        }
        int filledRight = left + Math.round(width * Math.clamp(fill, 0f, 1f));
        if (filledRight == left) {
            return;
        }
        graphics.fill(left, top, filledRight, bottom, argb(colours.fill(), alpha));
        graphics.fill(left, top, filledRight, top + 1, argb(colours.light(), alpha));
        if (height >= 4) {
            graphics.fill(left, bottom - 1, filledRight, bottom, argb(colours.shade(), alpha));
        }
    }

    /** A 0xRRGGBB colour with an alpha (0–255), as 0xAARRGGBB. */
    public static int argb(int rgb, int alpha) {
        return (alpha << 24) | (rgb & 0xFFFFFF);
    }
}
