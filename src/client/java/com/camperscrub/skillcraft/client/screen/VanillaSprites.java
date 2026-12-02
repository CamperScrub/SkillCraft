package com.camperscrub.skillcraft.client.screen;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/**
 * The vanilla GUI sprites the skills screens are built from. They come from the game's GUI atlas,
 * so a resource pack that restyles vanilla's buttons, tabs, popups and advancement boxes restyles
 * these screens too. All of them stretch to any size (nine-slice).
 */
final class VanillaSprites {

    /** The dark window behind a page (vanilla popups). */
    static final Identifier PANEL = Identifier.withDefaultNamespace("popup/background");
    /** A skill card: a stone button, lighter while hovered. */
    static final Identifier CARD = Identifier.withDefaultNamespace("widget/button");
    static final Identifier CARD_HOVERED = Identifier.withDefaultNamespace("widget/button_highlighted");
    /** Page tabs, as on the world creation screen. */
    static final Identifier TAB = Identifier.withDefaultNamespace("widget/tab");
    static final Identifier TAB_SELECTED = Identifier.withDefaultNamespace("widget/tab_selected");
    static final Identifier TAB_HOVERED = Identifier.withDefaultNamespace("widget/tab_highlighted");
    /** Tree nodes, from the advancements screen: owned (gold), buyable (blue), locked (dark). */
    static final Identifier NODE_OWNED = Identifier.withDefaultNamespace("advancements/box_obtained");
    static final Identifier NODE_OPEN = Identifier.withDefaultNamespace("advancements/box_unobtained");
    static final Identifier NODE_LOCKED = Identifier.withDefaultNamespace("advancements/title_box");

    private VanillaSprites() {
    }

    static void draw(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int width, int height) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, width, height);
    }
}
