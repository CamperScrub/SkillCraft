package com.camperscrub.skillcraft.client.screen;

import com.camperscrub.skillcraft.ability.AbilityTimings;
import com.camperscrub.skillcraft.ability.SuperAbilities;
import com.camperscrub.skillcraft.ability.SuperAbility;
import com.camperscrub.skillcraft.feedback.Descriptions;
import com.camperscrub.skillcraft.feedback.Numbers;
import com.camperscrub.skillcraft.feedback.PassiveSummary;
import com.camperscrub.skillcraft.feedback.SkillPalette;
import com.camperscrub.skillcraft.perk.KeyActiveInfo;
import com.camperscrub.skillcraft.perk.TreeAbilityTuning;
import com.camperscrub.skillcraft.skill.NodeRef;
import com.camperscrub.skillcraft.skill.SharedNodes;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.skill.swordsmanship.Hemorrhage;
import com.camperscrub.skillcraft.tree.Capstone;
import com.camperscrub.skillcraft.tree.SkillTree;
import com.camperscrub.skillcraft.tree.SkillTrees;
import com.camperscrub.skillcraft.tree.TreeNode;
import com.camperscrub.skillcraft.util.Ticks;
import com.camperscrub.skillcraft.xp.XpCurve;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

import java.util.Map;
import java.util.Optional;

/**
 * The Overview tab of a skill's page: level and XP to the next level and milestone, every passive
 * with its value now and its next step, the milestone track, the super ability with its timings
 * for this player, and the tree's V perk. Read-only: it draws what the synced data says.
 */
final class SkillOverviewTab {

    private static final int WHITE = SkillsScreen.WHITE;
    private static final int GREY = SkillsScreen.GREY;
    private static final int DARK_GREY = SkillsScreen.DARK_GREY;
    private static final int COLUMN_GAP = 14;
    private static final int LINE = 10;

    private final Skill skill;
    private final SkillTree tree;
    private final XpCurve curve;

    SkillOverviewTab(Skill skill, XpCurve curve) {
        this.skill = skill;
        this.tree = SkillTrees.of(skill);
        this.curve = curve;
    }

    private static Font font() {
        return Minecraft.getInstance().font;
    }


    /**
     * Level and XP across the top, then two columns: passives and the milestone track on the
     * left, the super ability and the V perk on the right, each with a full description.
     *
     * @param x      the left edge of the content
     * @param inner  the content's width
     * @param bottom how far down the columns may go (the divider stops here)
     * @param xp     the player's total XP in the skill
     * @param ranks  the player's owned ranks in the skill's tree
     */
    void draw(GuiGraphicsExtractor graphics, int x, int top, int inner, int bottom, long xp, Map<String, Integer> ranks) {
        SkillPalette palette = SkillPalette.of(skill);
        int light = 0xFF000000 | palette.light();
        int level = curve.levelForXp(xp);
        int y = top;

        // Level and XP, full width
        SkillPage.bar(graphics, x, y + 2, inner, 6, curve.progressToNextLevel(xp), palette);
        y += 12;
        if (level >= curve.maxLevel()) {
            graphics.text(font(), Component.translatable("skillcraft.screen.skills.maxed", Numbers.grouped(xp)), x, y, GREY);
        } else {
            long toNext = curve.xpSpanOfLevel(xp) - curve.xpIntoLevel(xp);
            graphics.text(font(), Component.translatable("skillcraft.screen.overview.xp",
                    Numbers.grouped(curve.xpIntoLevel(xp)), Numbers.grouped(curve.xpSpanOfLevel(xp)),
                    Numbers.grouped(toNext)), x, y, GREY);
        }
        Optional<Capstone> next = tree.capstones().stream().filter(c -> level < c.level()).findFirst();
        Component milestone = next
                .<Component>map(c -> Component.translatable("skillcraft.screen.overview.milestone", c.level(),
                        Component.translatable(tree.translationKey(c.id())).withStyle(ChatFormatting.GOLD)))
                .orElse(Component.translatable("skillcraft.screen.overview.all_milestones"));
        graphics.text(font(), milestone, x + inner - font().width(milestone), y, GREY);
        y += 16;

        int columnWidth = (inner - COLUMN_GAP) / 2;
        int rightX = x + columnWidth + COLUMN_GAP;
        graphics.fill(rightX - COLUMN_GAP / 2, y, rightX - COLUMN_GAP / 2 + 1,
                bottom, 0x40FFFFFF); // a faint divider
        drawPassivesColumn(graphics, x, y, columnWidth, level, light);
        drawAbilityColumn(graphics, rightX, y, columnWidth, level, light, ranks);
    }

    private void drawPassivesColumn(GuiGraphicsExtractor graphics, int x, int y, int width, int level, int light) {
        y = heading(graphics, "skillcraft.screen.overview.passives", x, y);
        for (PassiveSummary passive : PassiveSummary.of(skill)) {
            graphics.text(font(), Component.translatable(passive.nameKey()), x, y, light);
            Component now = level < passive.unlockLevel()
                    ? Component.translatable("skillcraft.screen.overview.unlocks_at", passive.unlockLevel())
                    : Component.literal(passive.value().apply(level));
            y = wrapped(graphics, now, x + 4, y + LINE, width - 4, WHITE);
            y = wrapped(graphics, Component.translatable(passive.nameKey() + ".desc"), x + 4, y, width - 4, GREY);
            Component nextStep = passive.nextStep(level, curve.maxLevel())
                    .<Component>map(step -> Component.translatable("skillcraft.screen.overview.next", step.value(), step.level()))
                    .orElse(Component.translatable("skillcraft.screen.overview.best"));
            y = wrapped(graphics, nextStep, x + 4, y, width - 4, DARK_GREY) + 5;
        }

        // The milestone track: what each capstone gives and whether it's unlocked
        y = heading(graphics, "skillcraft.screen.overview.milestones", x, y + 2);
        for (Capstone capstone : tree.capstones()) {
            boolean unlocked = capstone.unlockedAt(level);
            Component name = Component.literal(capstone.level() + "  ").withStyle(ChatFormatting.DARK_GRAY)
                    .append(Component.translatable(tree.translationKey(capstone.id()))
                            .withStyle(unlocked ? ChatFormatting.GOLD : ChatFormatting.GRAY))
                    .append(unlocked ? Component.literal(" ✔").withStyle(ChatFormatting.GREEN) : Component.empty());
            graphics.text(font(), name, x, y, WHITE);
            y += LINE + 1;
        }
    }

    private void drawAbilityColumn(GuiGraphicsExtractor graphics, int x, int y, int width, int level, int light,
                                   Map<String, Integer> ranks) {
        SuperAbility ability = SuperAbilities.of(skill);
        y = heading(graphics, "skillcraft.screen.overview.ability", x, y);
        graphics.text(font(), ability.name(), x, y, light);
        y = wrapped(graphics, Component.translatable("skillcraft.screen.overview.ability_desc." + ability.id(),
                Descriptions.ability(ability.id())),
                x + 4, y + LINE, width - 4, GREY) + 3;
        if (level < AbilityTimings.UNLOCK_LEVEL) {
            wrapped(graphics, Component.translatable("skillcraft.screen.overview.unlocks_at", AbilityTimings.UNLOCK_LEVEL),
                    x + 4, y, width - 4, DARK_GREY);
            return;
        }
        int seconds = AbilityTimings.durationSeconds(level)
                + TreeAbilityTuning.extraSeconds(ranks.getOrDefault(TreeAbilityTuning.extendedNode(skill).id(), 0));
        boolean mastered = tree.capstone(SharedNodes.mastery(skill).id()).map(c -> c.unlockedAt(level)).orElse(false);
        long cooldown = TreeAbilityTuning.cooldownSeconds(
                ranks.getOrDefault(SharedNodes.quickRecovery(skill).id(), 0), mastered);
        y = wrapped(graphics, Component.translatable("skillcraft.screen.overview.timing", seconds,
                Ticks.minutesAndSeconds(cooldown)), x + 4, y, width - 4, WHITE);
        y = wrapped(graphics, growingEffect(level), x + 4, y, width - 4, WHITE);
        y = wrapped(graphics, Component.translatable("skillcraft.screen.overview.ready_key",
                Component.keybind("key.skillcraft.ready_ability").withStyle(ChatFormatting.YELLOW)),
                x + 4, y, width - 4, DARK_GREY) + 8;

        // The tree's V perk: what it does, and whether it's bought yet
        Optional<KeyActiveInfo> found = KeyActiveInfo.of(skill);
        if (found.isEmpty()) {
            return; // Herbalism has no V perk
        }
        KeyActiveInfo active = found.get();
        NodeRef node = active.node();
        boolean owned = ranks.getOrDefault(node.id(), 0) > 0;
        y = heading(graphics, "skillcraft.screen.overview.active_perk", x, y);
        graphics.text(font(), Component.translatable(node.translationKey()), x, y, owned ? light : GREY);
        y = wrapped(graphics, Component.translatable(node.descriptionKey(), Descriptions.node(node)),
                x + 4, y + LINE, width - 4, GREY) + 3;
        Component status = owned
                ? Component.translatable("skillcraft.screen.overview.active_timing",
                Component.keybind("key.skillcraft.use_active").withStyle(ChatFormatting.YELLOW),
                Ticks.toSecondsRoundedUp(active.cooldownTicks()))
                : Component.translatable("skillcraft.screen.overview.active_unowned",
                tree.node(node.id()).map(TreeNode::minLevel).orElse(0));
        wrapped(graphics, status, x + 4, y, width - 4, owned ? WHITE : DARK_GREY);
    }

    /** A section heading with a short underline; returns where the section's text starts. */
    private int heading(GuiGraphicsExtractor graphics, String key, int x, int y) {
        Component text = Component.translatable(key);
        graphics.text(font(), text, x, y, WHITE);
        graphics.fill(x, y + 10, x + font().width(text), y + 11, 0x80FFFFFF);
        return y + 15;
    }

    /** Draws {@code text} wrapped to {@code width}; returns the y below it. */
    private int wrapped(GuiGraphicsExtractor graphics, Component text, int x, int y, int width, int colour) {
        for (var line : font().split(text, width)) {
            graphics.text(font(), line, x, y, colour);
            y += LINE;
        }
        return y;
    }

    private Component growingEffect(int level) {
        if (skill == Skill.SWORDSMANSHIP) {
            return Component.translatable("skillcraft.screen.overview.hemorrhage",
                    Numbers.percent(Hemorrhage.bonusDamage(level)), Hemorrhage.maxStacks(level));
        }
        return SuperAbilities.of(skill).improvement(level);
    }
}
