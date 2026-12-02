package com.camperscrub.skillcraft.client.screen;

import com.camperscrub.skillcraft.feedback.SkillPalette;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Drawing helpers shared by the skills screens. */
final class SkillPage {

    private SkillPage() {
    }

    /** A progress bar in the HUD's style: dark track, then the fill with a light top row and a shaded bottom row. */
    static void bar(GuiGraphicsExtractor graphics, int left, int top, int width, int height, float fill,
                    SkillPalette palette) {
        int right = left + width;
        int bottom = top + height;
        graphics.fill(left, top, right, bottom, 0xFF000000 | palette.trackEdge());
        graphics.fill(left + 1, top + 1, right - 1, bottom - 1, 0xFF000000 | palette.track());
        int filledRight = left + Math.round(width * Math.clamp(fill, 0f, 1f));
        if (filledRight > left) {
            graphics.fill(left, top, filledRight, bottom, 0xFF000000 | palette.fill());
            graphics.fill(left, top, filledRight, top + 1, 0xFF000000 | palette.light());
            graphics.fill(left, bottom - 1, filledRight, bottom, 0xFF000000 | palette.shade());
        }
    }

    static String formatted(long number) {
        return String.format("%,d", number);
    }
}
