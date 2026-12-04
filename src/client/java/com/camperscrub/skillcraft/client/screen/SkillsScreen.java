package com.camperscrub.skillcraft.client.screen;

import com.camperscrub.skillcraft.client.hud.SkillIcons;
import com.camperscrub.skillcraft.data.PlayerSkills;
import com.camperscrub.skillcraft.data.PlayerTrees;
import com.camperscrub.skillcraft.data.SkillAttachments;
import com.camperscrub.skillcraft.feedback.Numbers;
import com.camperscrub.skillcraft.feedback.SkillPalette;
import com.camperscrub.skillcraft.feedback.SkillStyle;
import com.camperscrub.skillcraft.feedback.SkillTier;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.tree.SkillTrees;
import com.camperscrub.skillcraft.tree.TreeRules;
import com.camperscrub.skillcraft.xp.XpCurve;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

/**
 * The skills screen's main page: the four skill cards in a 2×2 grid, each with its level,
 * progress, unspent points and tier frame. Clicking a card opens that skill's page. Opened with
 * the "Open Skills" key (K by default).
 */
public final class SkillsScreen extends Screen {

    static final int CARD_WIDTH = 170;
    static final int CARD_HEIGHT = 62;
    private static final int GAP = 8;
    private static final int PADDING = 8;
    private static final int BAR_HEIGHT = 5;

    static final int PANEL = 0xAA101010;
    static final int PANEL_HOVER = 0xCC202020;
    static final int WHITE = 0xFFFFFFFF;
    static final int GREY = 0xFFAAAAAA;
    static final int DARK_GREY = 0xFF666666;
    static final int GREEN = 0xFF55FF55;

    private final XpCurve curve;
    private final TreeRules treeRules;

    public SkillsScreen(XpCurve curve, TreeRules treeRules) {
        super(Component.translatable("skillcraft.screen.skills.title"));
        this.curve = curve;
        this.treeRules = treeRules;
    }

    @Override
    public boolean isPauseScreen() {
        return false; // like the inventory: the game keeps running behind it
    }

    private int gridLeft() {
        return width / 2 - CARD_WIDTH - GAP / 2;
    }

    private static int rows() {
        return (Skill.values().length + 1) / 2;
    }

    private int gridTop() {
        return height / 2 - (rows() * CARD_HEIGHT + (rows() - 1) * GAP) / 2;
    }

    /** Cards go two to a row; a lone card on the last row is centred. */
    private int cardX(int index) {
        boolean alone = index == Skill.values().length - 1 && index % 2 == 0;
        return alone ? width / 2 - CARD_WIDTH / 2 : gridLeft() + (index % 2) * (CARD_WIDTH + GAP);
    }

    /** The card under the mouse, or null. Cards go left to right, top to bottom. */
    private Skill cardAt(double mouseX, double mouseY) {
        Skill[] all = Skill.values();
        for (int i = 0; i < all.length; i++) {
            int x = cardX(i);
            int y = gridTop() + (i / 2) * (CARD_HEIGHT + GAP);
            if (mouseX >= x && mouseX < x + CARD_WIDTH && mouseY >= y && mouseY < y + CARD_HEIGHT) {
                return all[i];
            }
        }
        return null;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        Skill clicked = event.button() == InputConstants.MOUSE_BUTTON_LEFT ? cardAt(event.x(), event.y()) : null;
        if (clicked != null && minecraft != null) {
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0f));
            minecraft.gui.setScreen(new SkillScreen(this, clicked, curve, treeRules));
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        if (minecraft == null || minecraft.player == null) {
            return;
        }
        PlayerSkills skills = minecraft.player.getAttachedOrElse(SkillAttachments.PLAYER_SKILLS, PlayerSkills.EMPTY);
        PlayerTrees trees = minecraft.player.getAttachedOrElse(SkillAttachments.PLAYER_TREES, PlayerTrees.EMPTY);

        graphics.centeredText(font, title, width / 2, gridTop() - 18, WHITE);
        Skill hovered = cardAt(mouseX, mouseY);
        Skill[] all = Skill.values();
        int totalLevel = 0;
        for (int i = 0; i < all.length; i++) {
            int x = cardX(i);
            int y = gridTop() + (i / 2) * (CARD_HEIGHT + GAP);
            totalLevel += drawCard(graphics, all[i], skills.xp(all[i]), trees, x, y, all[i] == hovered);
        }
        int below = gridTop() + rows() * CARD_HEIGHT + (rows() - 1) * GAP + 10;
        graphics.centeredText(font, Component.translatable("skillcraft.screen.skills.total", totalLevel),
                width / 2, below, GREY);
        graphics.centeredText(font, Component.translatable("skillcraft.screen.skills.hint"), width / 2, below + 12,
                DARK_GREY);
    }

    /** Draws one skill's card and returns its level. */
    private int drawCard(GuiGraphicsExtractor graphics, Skill skill, long xp, PlayerTrees trees, int left, int top,
                         boolean hovered) {
        int level = curve.levelForXp(xp);
        int right = left + CARD_WIDTH;
        int bottom = top + CARD_HEIGHT;
        SkillPalette palette = SkillPalette.of(skill);

        VanillaSprites.draw(graphics, hovered ? VanillaSprites.CARD_HOVERED : VanillaSprites.CARD,
                left, top, CARD_WIDTH, CARD_HEIGHT);
        CardFrame.draw(graphics, SkillTier.forLevel(level), left, top, right, bottom);

        // Icon, name and level
        graphics.item(SkillIcons.of(skill), left + PADDING, top + 6);
        graphics.text(font, SkillStyle.name(skill), left + PADDING + 20, top + 6, WHITE);
        Component levelText = Component.translatable("skillcraft.screen.skills.level", level);
        graphics.text(font, levelText, left + PADDING + 20, top + 16, 0xFF000000 | palette.light());

        // Progress bar
        int barLeft = left + PADDING;
        int barWidth = CARD_WIDTH - 2 * PADDING;
        int barY = top + 30;
        SkillPage.bar(graphics, barLeft, barY, barWidth, BAR_HEIGHT, curve.progressToNextLevel(xp), palette);

        // XP detail and unspent points
        Component detail = level == curve.maxLevel()
                ? Component.translatable("skillcraft.screen.skills.maxed", Numbers.grouped(xp))
                : Component.translatable("skillcraft.screen.skills.progress",
                Numbers.grouped(curve.xpIntoLevel(xp)), Numbers.grouped(curve.xpSpanOfLevel(xp)));
        graphics.text(font, detail, barLeft, top + 39, 0xFFDDDDDD);
        int unspent = Math.max(treeRules.pointsAvailable(SkillTrees.of(skill), trees.ranks(skill), level), 0);
        Component points = Component.translatable("skillcraft.screen.skills.points", unspent);
        graphics.text(font, points, barLeft, top + 50, unspent > 0 ? GREEN : 0xFFBBBBBB);
        return level;
    }
}
