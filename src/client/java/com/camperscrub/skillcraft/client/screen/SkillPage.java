package com.camperscrub.skillcraft.client.screen;

import com.camperscrub.skillcraft.client.hud.HudBar;
import com.camperscrub.skillcraft.feedback.SkillPalette;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Drawing helpers shared by the skills screens. */
final class SkillPage {

    private SkillPage() {
    }

    /** A progress bar in the HUD's style: dark track, then the fill with a light top row and a shaded bottom row. */
    static void bar(GuiGraphicsExtractor graphics, int left, int top, int width, int height, float fill,
                    SkillPalette palette) {
        HudBar.draw(graphics, left, top, width, height, fill, HudBar.Colours.of(palette), 255);
    }
}
