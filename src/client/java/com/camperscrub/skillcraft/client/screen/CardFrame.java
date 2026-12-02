package com.camperscrub.skillcraft.client.screen;

import com.camperscrub.skillcraft.feedback.SkillTier;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;

/**
 * Draws a skill card's tier frame: none, then bronze, silver and gold borders with a glint that
 * sweeps around them every few seconds, then an animated diamond frame with a moving prismatic
 * shimmer, a soft pulsing glow and sparkles drifting off the edges.
 */
final class CardFrame {

    private static final long GLINT_MILLIS = 700;
    private static final int GLINT_LENGTH = 24;

    private CardFrame() {
    }

    static void draw(GuiGraphicsExtractor graphics, SkillTier tier, int left, int top, int right, int bottom) {
        if (tier == SkillTier.NONE) {
            return;
        }
        long now = Util.getMillis();
        if (tier == SkillTier.DIAMOND) {
            diamond(graphics, left, top, right, bottom, now);
            return;
        }
        int colour = 0xFF000000 | tier.border();
        graphics.outline(left, top, right - left, bottom - top, colour);
        long phase = now % tier.glintEvery();
        if (phase < GLINT_MILLIS) {
            float progress = phase / (float) GLINT_MILLIS;
            glint(graphics, left, top, right, bottom, progress, 0xFFFFFFFF);
        }
    }

    /** A bright segment travelling along the top edge and back along the bottom. */
    private static void glint(GuiGraphicsExtractor graphics, int left, int top, int right, int bottom, float progress,
                              int colour) {
        int width = right - left;
        int x = left + Math.round((width + GLINT_LENGTH) * progress) - GLINT_LENGTH;
        int from = Math.max(left, x);
        int to = Math.min(right, x + GLINT_LENGTH);
        if (to > from) {
            graphics.fill(from, top, to, top + 1, colour);
            graphics.fill(right - (to - left), bottom - 1, right - (from - left), bottom, colour);
        }
    }

    private static void diamond(GuiGraphicsExtractor graphics, int left, int top, int right, int bottom, long now) {
        // Soft pulsing glow behind the frame
        float pulse = 0.5f + 0.5f * Mth.sin(now / 400f);
        int glowAlpha = Math.round(30 + 40 * pulse);
        graphics.fill(left - 2, top - 2, right + 2, bottom + 2, (glowAlpha << 24) | 0x9FEFFF);

        // Prismatic shimmer: each pixel of the edge takes a hue that moves around the frame
        int width = right - left;
        int height = bottom - top;
        int perimeter = 2 * (width + height);
        for (int i = 0; i < perimeter; i += 2) {
            int colour = prism(i / (float) perimeter + now / 3000f);
            int[] at = edgePoint(i, left, top, width, height);
            graphics.fill(at[0], at[1], at[0] + 2, at[1] + 1, colour);
            graphics.fill(at[0], at[1], at[0] + 1, at[1] + 2, colour);
        }

        // Sparkles drifting off the edges
        for (int s = 0; s < 6; s++) {
            long life = (now + s * 517L) % 1500;
            int seed = (int) ((now + s * 517L) / 1500) * 31 + s * 97;
            int[] start = edgePoint(Math.floorMod(seed * 2654435761L, perimeter), left, top, width, height);
            int drift = (int) (life / 150);
            int alpha = 255 - (int) (life * 255 / 1500);
            graphics.fill(start[0], start[1] - drift, start[0] + 1, start[1] - drift + 1, (alpha << 24) | 0xFFFFFF);
        }
    }

    /** The point {@code distance} pixels clockwise round the frame from its top-left corner. */
    private static int[] edgePoint(long distance, int left, int top, int width, int height) {
        int d = (int) distance;
        if (d < width) {
            return new int[]{left + d, top};
        }
        d -= width;
        if (d < height) {
            return new int[]{left + width - 1, top + d};
        }
        d -= height;
        if (d < width) {
            return new int[]{left + width - 1 - d, top + height - 1};
        }
        d -= width;
        return new int[]{left, top + height - 1 - Math.min(d, height - 1)};
    }

    /** A pale pastel colour moving through the rainbow, mixed towards cyan-white. */
    private static int prism(float hue) {
        int rgb = Mth.hsvToRgb(hue - (float) Math.floor(hue), 0.35f, 1.0f);
        return 0xFF000000 | rgb;
    }
}
