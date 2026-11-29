package com.camperscrub.skillcraft.client.hud;

import com.camperscrub.skillcraft.data.PlayerSkills;
import com.camperscrub.skillcraft.data.SkillAttachments;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.tree.SkillPointRules;
import com.camperscrub.skillcraft.xp.LevelWatcher;
import com.camperscrub.skillcraft.xp.XpCurve;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.ToastManager;

import java.util.EnumMap;
import java.util.Map;

/**
 * Shows a {@link LevelUpToast} whenever a skill earns skill points. Milestones get the server's
 * big title instead, so they're skipped here.
 */
public final class LevelUpToasts {

    private final LevelWatcher watcher = new LevelWatcher();
    private final XpCurve curve;
    private final SkillPointRules pointRules;

    public LevelUpToasts(XpCurve curve, SkillPointRules pointRules) {
        this.curve = curve;
        this.pointRules = pointRules;
    }

    /** Call every client tick. */
    public void tick(Minecraft client) {
        if (client.player == null) {
            watcher.reset(); // left the world
            return;
        }
        PlayerSkills skills = client.player.getAttachedOrElse(SkillAttachments.PLAYER_SKILLS, PlayerSkills.EMPTY);
        Map<Skill, Integer> levels = new EnumMap<>(Skill.class);
        for (Skill skill : Skill.values()) {
            levels.put(skill, curve.levelForXp(skills.xp(skill)));
        }
        for (LevelWatcher.LevelUp up : watcher.update(levels)) {
            int points = pointRules.pointsEarned(up.oldLevel(), up.newLevel());
            boolean milestone = pointRules.milestoneCrossed(up.oldLevel(), up.newLevel()).isPresent();
            if (points > 0 && !milestone) {
                show(client.gui.toastManager(), up.skill(), up.newLevel(), points);
            }
        }
    }

    private static void show(ToastManager toasts, Skill skill, int level, int points) {
        LevelUpToast showing = toasts.getToast(LevelUpToast.class, skill);
        if (showing == null) {
            toasts.addToast(new LevelUpToast(skill, level, points));
        } else {
            showing.add(level, points);
        }
    }
}
