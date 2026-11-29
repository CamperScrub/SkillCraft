package com.camperscrub.skillcraft.client.hud;

import com.camperscrub.skillcraft.feedback.SkillPalette;
import com.camperscrub.skillcraft.skill.Skill;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastManager;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/**
 * "⛏ Mining Level 40 / +1 Skill Point" on vanilla's advancement frame. One per skill: another
 * level-up while it's showing updates it and restarts its timer instead of stacking a new one.
 */
public final class LevelUpToast implements Toast {

    private static final Identifier BACKGROUND = Identifier.withDefaultNamespace("toast/advancement");
    private static final long DISPLAY_MILLIS = 5000;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int GREEN = 0xFF55FF55;

    private final Skill skill;
    private int level;
    private int points;
    private boolean restartTimer = true;
    private long shownSince;
    private Visibility visibility = Visibility.SHOW;

    public LevelUpToast(Skill skill, int level, int points) {
        this.skill = skill;
        this.level = level;
        this.points = points;
    }

    /** Another level-up while showing: the new level, the points added up, and a fresh 5 seconds. */
    void add(int newLevel, int morePoints) {
        level = newLevel;
        points += morePoints;
        restartTimer = true;
    }

    /** One toast per skill: the toast manager finds an existing one by this. */
    @Override
    public Object getToken() {
        return skill;
    }

    @Override
    public Visibility getWantedVisibility() {
        return visibility;
    }

    /** {@code time} is how long this toast has been on screen, in milliseconds. */
    @Override
    public void update(ToastManager manager, long time) {
        if (restartTimer) {
            shownSince = time;
            restartTimer = false;
        }
        boolean expired = time - shownSince >= DISPLAY_MILLIS * manager.getNotificationDisplayTimeMultiplier();
        visibility = expired ? Visibility.HIDE : Visibility.SHOW;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, Font font, long time) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, BACKGROUND, 0, 0, width(), height());
        graphics.item(SkillIcons.of(skill), 8, 8);
        Component title = Component.translatable("skillcraft.toast.title",
                Component.translatable(skill.translationKey()).withColor(SkillPalette.of(skill).light()),
                level);
        graphics.text(font, title, 30, 7, WHITE, false);
        String key = points == 1 ? "skillcraft.levelup.point" : "skillcraft.levelup.points";
        graphics.text(font, Component.translatable(key, points), 30, 18, GREEN, false);
    }
}
