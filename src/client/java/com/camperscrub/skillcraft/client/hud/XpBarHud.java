package com.camperscrub.skillcraft.client.hud;

import com.camperscrub.skillcraft.data.PlayerSkills;
import com.camperscrub.skillcraft.data.SkillAttachments;
import com.camperscrub.skillcraft.feedback.Numbers;
import com.camperscrub.skillcraft.feedback.SkillPalette;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.xp.XpChangeTracker;
import com.camperscrub.skillcraft.xp.XpCurve;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

/**
 * The skill XP bar at the top of the screen, where a boss bar would be: "⛏ Mining 812  +1,300 XP"
 * over a bar in the skill's colour. Fades out a few seconds after the last XP gain.
 */
public final class XpBarHud implements HudElement {

    private static final int SHOW_TICKS = 60;          // fully visible for 3 seconds
    private static final int FADE_TICKS = 20;          // then fades over 1 second
    private static final int MIN_VISIBLE_ALPHA = 5;    // text with almost no alpha draws fully opaque
    private static final int SLIDE_TICKS = 6;          // boss bars slide back up over 0.3 s, after the fade
    private static final int BAR_WIDTH = 182;          // same width as vanilla's boss bar
    private static final int BAR_HEIGHT = 5;
    private static final int TEXT_Y = 4;
    private static final int BAR_Y = 15;
    private static final int TOTAL_HEIGHT = 22;        // label + bar + a little gap
    private static final int ICON_SIZE = 8;            // a half-size item, as tall as the text
    private static final int ICON_GAP = 3;
    private static final int GAIN_GAP = 4;
    private static final int WHITE = 0xFFFFFF;
    private static final int GOLD = 0xFFAA00;

    private final XpChangeTracker tracker;
    private final XpCurve curve;

    public XpBarHud(XpChangeTracker tracker, XpCurve curve) {
        this.tracker = tracker;
        this.curve = curve;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft client = Minecraft.getInstance();
        Optional<Skill> active = tracker.activeSkill();
        if (client.player == null || active.isEmpty()) {
            return;
        }
        int alpha = alphaFor(tracker.ticksSinceGain());
        if (alpha < MIN_VISIBLE_ALPHA) {
            return;
        }

        Skill skill = active.get();
        long xp = client.player.getAttachedOrElse(SkillAttachments.PLAYER_SKILLS, PlayerSkills.EMPTY).xp(skill);
        int level = curve.levelForXp(xp);
        boolean maxed = level == curve.maxLevel();
        float progress = maxed ? 1 : curve.progressToNextLevel(xp);
        SkillPalette palette = SkillPalette.of(skill);
        Font font = client.font;

        // The label, centred over the bar. Items can't fade, so the icon only shows while fully visible.
        Component name = Component.translatable(skill.translationKey()).append(" " + level);
        Component gain = maxed
                ? Component.translatable("skillcraft.hud.mastered")
                : Component.literal("+" + Numbers.grouped(tracker.recentGain()) + " XP");
        boolean showIcon = alpha == 255;
        int iconWidth = showIcon ? ICON_SIZE + ICON_GAP : 0;
        int labelWidth = iconWidth + font.width(name) + GAIN_GAP + font.width(gain);
        int x = graphics.guiWidth() / 2 - labelWidth / 2;
        if (showIcon) {
            drawIcon(graphics, SkillIcons.of(skill), x, TEXT_Y);
            x += iconWidth;
        }
        graphics.text(font, name, x, TEXT_Y, HudBar.argb(WHITE, alpha), true);
        x += font.width(name) + GAIN_GAP;
        graphics.text(font, gain, x, TEXT_Y, HudBar.argb(maxed ? GOLD : palette.light(), alpha), true);

        int left = graphics.guiWidth() / 2 - BAR_WIDTH / 2;
        HudBar.draw(graphics, left, BAR_Y, BAR_WIDTH, BAR_HEIGHT, progress, HudBar.Colours.of(palette), alpha);
    }

    /** An item at half size, so it sits in a line of text. */
    private static void drawIcon(GuiGraphicsExtractor graphics, ItemStack icon, int x, int y) {
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(0.5f, 0.5f);
        graphics.item(icon, 0, 0);
        graphics.pose().popMatrix();
    }

    /** 255 while showing, then fading to 0. */
    private static int alphaFor(int ticksSinceGain) {
        if (ticksSinceGain <= SHOW_TICKS) {
            return 255;
        }
        int fadeTick = ticksSinceGain - SHOW_TICKS;
        if (fadeTick >= FADE_TICKS) {
            return 0;
        }
        return 255 - fadeTick * 255 / FADE_TICKS;
    }

    /** How far down other top-of-screen elements should move right now (0 when hidden). */
    public int verticalSpaceUsed() {
        if (Minecraft.getInstance().player == null || tracker.activeSkill().isEmpty()) {
            return 0;
        }
        int ticks = tracker.ticksSinceGain();
        int fadeEnds = SHOW_TICKS + FADE_TICKS;
        if (ticks <= fadeEnds) {
            return TOTAL_HEIGHT;                       // our bar is still visible (even faintly): keep the space
        }
        int slideTick = ticks - fadeEnds;
        if (slideTick >= SLIDE_TICKS) {
            return 0;                                  // fully back in place
        }
        return TOTAL_HEIGHT * (SLIDE_TICKS - slideTick) / SLIDE_TICKS;
    }
}
