package com.camperscrub.skillcraft.client.screen;

import com.camperscrub.skillcraft.util.Ticks;
import com.camperscrub.skillcraft.ability.AbilityTimings;
import com.camperscrub.skillcraft.ability.SuperAbilities;
import com.camperscrub.skillcraft.ability.SuperAbility;
import com.camperscrub.skillcraft.client.hud.SkillIcons;
import com.camperscrub.skillcraft.data.PerkToggles;
import com.camperscrub.skillcraft.data.PlayerSkills;
import com.camperscrub.skillcraft.data.PlayerTrees;
import com.camperscrub.skillcraft.data.SkillAttachments;
import com.camperscrub.skillcraft.feedback.Descriptions;
import com.camperscrub.skillcraft.feedback.Numbers;
import com.camperscrub.skillcraft.feedback.PassiveSummary;
import com.camperscrub.skillcraft.feedback.SkillPalette;
import com.camperscrub.skillcraft.feedback.SkillStyle;
import com.camperscrub.skillcraft.network.BuyNodesPayload;
import com.camperscrub.skillcraft.network.RespecPayload;
import com.camperscrub.skillcraft.network.TogglePerkPayload;
import com.camperscrub.skillcraft.perk.KeyActiveInfo;
import com.camperscrub.skillcraft.perk.TreeAbilityTuning;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.skill.swordsmanship.Hemorrhage;
import com.camperscrub.skillcraft.tree.BuyResult;
import com.camperscrub.skillcraft.tree.Capstone;
import com.camperscrub.skillcraft.tree.SkillTree;
import com.camperscrub.skillcraft.tree.SkillTrees;
import com.camperscrub.skillcraft.tree.TreeDraft;
import com.camperscrub.skillcraft.tree.TreeLayout;
import com.camperscrub.skillcraft.tree.TreeNode;
import com.camperscrub.skillcraft.tree.TreeRules;
import com.camperscrub.skillcraft.xp.XpCurve;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Util;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * One skill's page, opened from a card on the skills screen, with two tabs:
 * <ul>
 *   <li><b>Overview</b>: level, XP to the next level and the next milestone, every passive with
 *   its value now and its next step, and the super ability.</li>
 *   <li><b>Skill tree</b>: points, the milestone track, one column per branch, and the respec
 *   buttons. Click a node to line up its next rank and right-click to take one back; nothing is
 *   bought until Confirm. Right-clicking an owned switchable perk (Replanter, Sawmill, Glassblower) with
 *   nothing lined up on it switches it off or on. The server checks everything; this page only shows
 *   what the synced data says.</li>
 * </ul>
 */
public final class SkillScreen extends Screen {

    private enum Tab { OVERVIEW, TREE }

    private static final int MAX_PANEL_WIDTH = 430;
    private static final int TOP = 8;
    private static final int COLUMN_GAP = 8;
    private static final int NODE_HEIGHT = 20; // one line of text, centred in the advancement box
    private static final int NODE_GAP = 3;
    private static final int CAPSTONE_HEIGHT = 20;
    private static final int TABS_Y = TOP + 24;
    private static final int TAB_WIDTH = 96;
    private static final int TAB_HEIGHT = 24;
    /** The page panel starts just under the tabs, so the selected tab joins onto it. */
    private static final int PANEL_TOP = TABS_Y + TAB_HEIGHT - 2;
    private static final int PANEL_PADDING = 9;
    private static final long CONFIRM_MILLIS = 3000;

    private static final int WHITE = SkillsScreen.WHITE;
    private static final int GREY = SkillsScreen.GREY;
    private static final int DARK_GREY = SkillsScreen.DARK_GREY;
    private static final int GREEN = SkillsScreen.GREEN;
    private static final int GOLD = 0xFFF2C12E;
    private static final int RED = 0xFFE05050;
    private static final int PURPLE = 0xFFB57CF0;
    private static final int YELLOW = 0xFFFFFF55;

    /** Where a node was drawn this frame, for clicks and tooltips. */
    private record NodeBox(TreeNode node, int x, int y, int width, int height) {
        boolean contains(double mouseX, double mouseY) {
            return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
        }
    }

    private final Screen parent;
    private final Skill skill;
    private final SkillTree tree;
    private final XpCurve curve;
    private final TreeRules treeRules;
    private final List<NodeBox> nodeBoxes = new ArrayList<>();
    private Tab tab = Tab.OVERVIEW;
    private final TreeDraft draft;
    private Button respecButton;
    private Button confirmButton;
    private Button cancelButton;
    private long respecArmedUntil;

    public SkillScreen(Screen parent, Skill skill, XpCurve curve, TreeRules treeRules) {
        super(SkillStyle.name(skill));
        this.parent = parent;
        this.skill = skill;
        this.tree = SkillTrees.of(skill);
        this.curve = curve;
        this.treeRules = treeRules;
        this.draft = new TreeDraft(tree, treeRules);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        if (minecraft != null) {
            minecraft.gui.setScreen(parent); // Escape goes back to the cards
        }
    }

    private int panelWidth() {
        return Math.min(width - 20, MAX_PANEL_WIDTH);
    }

    private int panelLeft() {
        return width / 2 - panelWidth() / 2;
    }

    @Override
    protected void init() {
        int left = panelLeft();
        int right = left + panelWidth();
        addRenderableWidget(Button.builder(Component.translatable("skillcraft.screen.back"), button -> onClose())
                .bounds(left, TOP, 50, 20).build());
        respecButton = null;
        confirmButton = null;
        cancelButton = null;
        if (tab == Tab.TREE) {
            int y = height - 26;
            confirmButton = addRenderableWidget(Button.builder(confirmLabel(), button -> confirm())
                    .bounds(width / 2 - 158, y, 100, 20).build());
            cancelButton = addRenderableWidget(Button.builder(Component.translatable("skillcraft.screen.tree.cancel"),
                    button -> draft.clear()).bounds(width / 2 - 54, y, 60, 20).build());
            respecButton = addRenderableWidget(Button.builder(respecLabel(), button -> respec())
                    .bounds(width / 2 + 10, y, 148, 20).build());
            updateButtons();
        }
    }

    private Component confirmLabel() {
        return draft.isEmpty()
                ? Component.translatable("skillcraft.screen.tree.confirm_none")
                : Component.translatable("skillcraft.screen.tree.confirm", draft.pending().size());
    }

    /** Sends every lined-up rank to the server in the order they were picked. */
    private void confirm() {
        if (!draft.isEmpty()) {
            ClientPlayNetworking.send(new BuyNodesPayload(skill.id(), draft.pending()));
            draft.clear();
            if (minecraft != null) {
                minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.PLAYER_LEVELUP, 1.4f, 0.4f));
            }
        }
    }

    private void updateButtons() {
        if (confirmButton != null) {
            confirmButton.setMessage(confirmLabel());
            confirmButton.active = !draft.isEmpty();
            cancelButton.active = !draft.isEmpty();
        }
        if (respecButton != null) {
            respecButton.setMessage(respecLabel());
            respecButton.active = !ranks().isEmpty();
        }
    }

    private int panelBottom() {
        return tab == Tab.TREE ? height - 32 : height - 8;
    }

    /** The tab under the mouse, or null. Tabs sit side by side on the panel's top edge. */
    private Tab tabAt(double mouseX, double mouseY) {
        for (Tab each : Tab.values()) {
            int x = panelLeft() + 4 + each.ordinal() * (TAB_WIDTH + 2);
            if (mouseX >= x && mouseX < x + TAB_WIDTH && mouseY >= TABS_Y && mouseY < TABS_Y + TAB_HEIGHT) {
                return each;
            }
        }
        return null;
    }

    private void drawTabs(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        Tab hovered = tabAt(mouseX, mouseY);
        for (Tab each : Tab.values()) {
            int x = panelLeft() + 4 + each.ordinal() * (TAB_WIDTH + 2);
            var sprite = each == tab ? VanillaSprites.TAB_SELECTED
                    : each == hovered ? VanillaSprites.TAB_HOVERED : VanillaSprites.TAB;
            VanillaSprites.draw(graphics, sprite, x, TABS_Y, TAB_WIDTH, TAB_HEIGHT);
            Component label = Component.translatable(each == Tab.OVERVIEW
                    ? "skillcraft.screen.tab.overview" : "skillcraft.screen.tab.tree");
            graphics.centeredText(font, label, x + TAB_WIDTH / 2, TABS_Y + 8, each == tab ? WHITE : GREY);
        }
    }

    private void switchTo(Tab next) {
        tab = next;
        respecArmedUntil = 0;
        rebuildWidgets();
    }

    private Component respecLabel() {
        return Util.getMillis() < respecArmedUntil
                ? Component.translatable("skillcraft.screen.respec.confirm").withStyle(ChatFormatting.RED)
                : Component.translatable("skillcraft.screen.respec", String.format("%,d", TreeRules.respecXpCost()));
    }

    /** Respec needs two clicks within 3 seconds, so it can't happen by accident. */
    private void respec() {
        long now = Util.getMillis();
        if (now < respecArmedUntil) {
            ClientPlayNetworking.send(new RespecPayload(skill.id()));
            draft.clear();
            respecArmedUntil = 0;
        } else {
            respecArmedUntil = now + CONFIRM_MILLIS;
        }
    }

    @Override
    public void tick() {
        draft.revalidate(ranks(), level()); // the server's data moved under the draft
        updateButtons();
    }

    // ---- Player data, read fresh every frame (the server syncs it) ----

    private long xp() {
        return minecraft == null || minecraft.player == null ? 0
                : minecraft.player.getAttachedOrElse(SkillAttachments.PLAYER_SKILLS, PlayerSkills.EMPTY).xp(skill);
    }

    private int level() {
        return curve.levelForXp(xp());
    }

    private Map<String, Integer> ranks() {
        return minecraft == null || minecraft.player == null ? Map.of()
                : minecraft.player.getAttachedOrElse(SkillAttachments.PLAYER_TREES, PlayerTrees.EMPTY).ranks(skill);
    }

    private boolean isOn(String nodeId) {
        return minecraft == null || minecraft.player == null
                || minecraft.player.getAttachedOrElse(SkillAttachments.PERK_TOGGLES, PerkToggles.EMPTY).isOn(skill, nodeId);
    }

    // ---- Drawing ----

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        if (minecraft == null || minecraft.player == null) {
            return;
        }
        int left = panelLeft();
        graphics.item(SkillIcons.of(skill), left + 58, TOP + 2);
        graphics.text(font, title, left + 78, TOP + 2, WHITE);
        graphics.text(font, Component.translatable("skillcraft.screen.skills.level", level()), left + 78, TOP + 12,
                0xFF000000 | SkillPalette.of(skill).light());
        VanillaSprites.draw(graphics, VanillaSprites.PANEL, left, PANEL_TOP, panelWidth(), panelBottom() - PANEL_TOP);
        drawTabs(graphics, mouseX, mouseY);
        int contentTop = PANEL_TOP + PANEL_PADDING;
        if (tab == Tab.OVERVIEW) {
            drawOverview(graphics, left, contentTop);
        } else {
            drawTree(graphics, left + PANEL_PADDING, contentTop, mouseX, mouseY);
        }
    }

    private static final int COLUMN_GAP_OVERVIEW = 14;
    private static final int LINE = 10;

    /**
     * Level and XP across the top, then two columns: passives and the milestone track on the
     * left, the super ability and the V perk on the right, each with a full description.
     */
    private void drawOverview(GuiGraphicsExtractor graphics, int left, int top) {
        SkillPalette palette = SkillPalette.of(skill);
        int light = 0xFF000000 | palette.light();
        long xp = xp();
        int level = level();
        int x = left + PANEL_PADDING;
        int inner = panelWidth() - 2 * PANEL_PADDING;
        int y = top;

        // Level and XP, full width
        SkillPage.bar(graphics, x, y + 2, inner, 6, curve.progressToNextLevel(xp), palette);
        y += 12;
        if (level >= curve.maxLevel()) {
            graphics.text(font, Component.translatable("skillcraft.screen.skills.maxed", SkillPage.formatted(xp)), x, y, GREY);
        } else {
            long toNext = curve.xpSpanOfLevel(xp) - curve.xpIntoLevel(xp);
            graphics.text(font, Component.translatable("skillcraft.screen.overview.xp",
                    SkillPage.formatted(curve.xpIntoLevel(xp)), SkillPage.formatted(curve.xpSpanOfLevel(xp)),
                    SkillPage.formatted(toNext)), x, y, GREY);
        }
        Optional<Capstone> next = tree.capstones().stream().filter(c -> level < c.level()).findFirst();
        Component milestone = next
                .<Component>map(c -> Component.translatable("skillcraft.screen.overview.milestone", c.level(),
                        Component.translatable(tree.translationKey(c.id())).withStyle(ChatFormatting.GOLD)))
                .orElse(Component.translatable("skillcraft.screen.overview.all_milestones"));
        graphics.text(font, milestone, x + inner - font.width(milestone), y, GREY);
        y += 16;

        int columnWidth = (inner - COLUMN_GAP_OVERVIEW) / 2;
        int rightX = x + columnWidth + COLUMN_GAP_OVERVIEW;
        graphics.fill(rightX - COLUMN_GAP_OVERVIEW / 2, y, rightX - COLUMN_GAP_OVERVIEW / 2 + 1,
                panelBottom() - PANEL_PADDING, 0x40FFFFFF); // a faint divider
        drawPassivesColumn(graphics, x, y, columnWidth, level, light);
        drawAbilityColumn(graphics, rightX, y, columnWidth, level, light);
    }

    private void drawPassivesColumn(GuiGraphicsExtractor graphics, int x, int y, int width, int level, int light) {
        y = heading(graphics, "skillcraft.screen.overview.passives", x, y);
        for (PassiveSummary passive : PassiveSummary.of(skill)) {
            graphics.text(font, Component.translatable(passive.nameKey()), x, y, light);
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
            graphics.text(font, name, x, y, WHITE);
            y += LINE + 1;
        }
    }

    private void drawAbilityColumn(GuiGraphicsExtractor graphics, int x, int y, int width, int level, int light) {
        SuperAbility ability = SuperAbilities.ALL.stream().filter(a -> a.skill() == skill).findFirst().orElseThrow();
        y = heading(graphics, "skillcraft.screen.overview.ability", x, y);
        graphics.text(font, ability.name(), x, y, light);
        y = wrapped(graphics, Component.translatable("skillcraft.screen.overview.ability_desc." + ability.id(),
                Descriptions.ability(ability.id())),
                x + 4, y + LINE, width - 4, GREY) + 3;
        if (level < AbilityTimings.UNLOCK_LEVEL) {
            wrapped(graphics, Component.translatable("skillcraft.screen.overview.unlocks_at", AbilityTimings.UNLOCK_LEVEL),
                    x + 4, y, width - 4, DARK_GREY);
            return;
        }
        Map<String, Integer> ranks = ranks();
        int seconds = AbilityTimings.durationSeconds(level) + TreeAbilityTuning.extraSecondsPerRank()
                * ranks.getOrDefault(TreeAbilityTuning.extendedNode(skill), 0);
        boolean mastered = tree.capstone(TreeAbilityTuning.MASTERY).map(c -> c.unlockedAt(level)).orElse(false);
        long cooldown = Math.round(AbilityTimings.cooldownSeconds() * TreeAbilityTuning.cooldownMultiplier(
                ranks.getOrDefault(TreeAbilityTuning.QUICK_RECOVERY, 0), mastered));
        y = wrapped(graphics, Component.translatable("skillcraft.screen.overview.timing", seconds,
                Ticks.minutesAndSeconds(cooldown)), x + 4, y, width - 4, WHITE);
        y = wrapped(graphics, growingEffect(level), x + 4, y, width - 4, WHITE);
        y = wrapped(graphics, Component.translatable("skillcraft.screen.overview.ready_key",
                Component.keybind("key.skillcraft.ready_ability").withStyle(ChatFormatting.YELLOW)),
                x + 4, y, width - 4, DARK_GREY) + 8;

        // The tree's V perk: what it does, and whether it's bought yet
        KeyActiveInfo active = KeyActiveInfo.of(skill);
        boolean owned = ranks.getOrDefault(active.node(), 0) > 0;
        y = heading(graphics, "skillcraft.screen.overview.active_perk", x, y);
        graphics.text(font, Component.translatable(tree.translationKey(active.node())), x, y, owned ? light : GREY);
        y = wrapped(graphics, Component.translatable(tree.translationKey(active.node()) + ".desc",
                Descriptions.node(skill, active.node())),
                x + 4, y + LINE, width - 4, GREY) + 3;
        Component status = owned
                ? Component.translatable("skillcraft.screen.overview.active_timing",
                Component.keybind("key.skillcraft.use_active").withStyle(ChatFormatting.YELLOW),
                Ticks.toSecondsRoundedUp(active.cooldownTicks()))
                : Component.translatable("skillcraft.screen.overview.active_unowned",
                tree.node(active.node()).map(TreeNode::minLevel).orElse(0));
        wrapped(graphics, status, x + 4, y, width - 4, owned ? WHITE : DARK_GREY);
    }

    /** A section heading with a short underline; returns where the section's text starts. */
    private int heading(GuiGraphicsExtractor graphics, String key, int x, int y) {
        Component text = Component.translatable(key);
        graphics.text(font, text, x, y, WHITE);
        graphics.fill(x, y + 10, x + font.width(text), y + 11, 0x80FFFFFF);
        return y + 15;
    }

    /** Draws {@code text} wrapped to {@code width}; returns the y below it. */
    private int wrapped(GuiGraphicsExtractor graphics, Component text, int x, int y, int width, int colour) {
        for (var line : font.split(text, width)) {
            graphics.text(font, line, x, y, colour);
            y += LINE;
        }
        return y;
    }

    private Component growingEffect(int level) {
        if (skill == Skill.SWORDSMANSHIP) {
            return Component.translatable("skillcraft.screen.overview.hemorrhage",
                    Numbers.percent(Hemorrhage.bonusDamage(level)), Hemorrhage.maxStacks(level));
        }
        return Component.translatable("skillcraft.ability.bonus_yield", AbilityTimings.steps(level) * 5);
    }

    private void drawTree(GuiGraphicsExtractor graphics, int left, int top, int mouseX, int mouseY) {
        int panelWidth = panelWidth() - 2 * PANEL_PADDING; // the width inside the panel
        int level = level();
        Map<String, Integer> ranks = draft.ranks(ranks()); // owned plus lined up
        int available = treeRules.pointsAvailable(tree, ranks, level);
        int spent = treeRules.pointsSpent(tree, ranks);

        Component points = Component.translatable("skillcraft.screen.tree.points",
                Math.max(available, 0), spent, tree.totalCost());
        if (!draft.isEmpty()) {
            points = points.copy().append(Component.translatable("skillcraft.screen.tree.unconfirmed",
                    draft.pending().size()).withStyle(ChatFormatting.YELLOW));
        }
        graphics.centeredText(font, points, width / 2, top, available > 0 ? GREEN : GREY);

        // Milestone track
        int y = top + 13;
        List<Capstone> capstones = tree.capstones();
        int capWidth = (panelWidth - (capstones.size() - 1) * 4) / capstones.size();
        List<Component> tooltip = null;
        for (int i = 0; i < capstones.size(); i++) {
            Capstone capstone = capstones.get(i);
            int x = left + i * (capWidth + 4);
            boolean unlocked = capstone.unlockedAt(level);
            VanillaSprites.draw(graphics, unlocked ? VanillaSprites.NODE_OWNED : VanillaSprites.NODE_LOCKED,
                    x, y, capWidth, CAPSTONE_HEIGHT);
            String levelText = String.valueOf(capstone.level());
            String name = font.plainSubstrByWidth(Component.translatable(tree.translationKey(capstone.id())).getString(),
                    capWidth - 18 - font.width(levelText));
            graphics.text(font, name, x + 6, y + 6, unlocked ? WHITE : GREY);
            graphics.text(font, levelText, x + capWidth - 6 - font.width(levelText), y + 6,
                    unlocked ? 0xFFF5E6B0 : DARK_GREY);
            if (mouseX >= x && mouseX < x + capWidth && mouseY >= y && mouseY < y + CAPSTONE_HEIGHT) {
                tooltip = capstoneTooltip(capstone, unlocked);
            }
        }

        // Branch columns
        y += CAPSTONE_HEIGHT + 8;
        List<TreeLayout.Column> columns = TreeLayout.columns(tree);
        int columnWidth = (panelWidth - (columns.size() - 1) * COLUMN_GAP) / columns.size();
        int bottomLimit = panelBottom() - PANEL_PADDING;
        int rows = TreeLayout.tallest(columns);
        int rowHeight = Math.max(NODE_HEIGHT + 1, Math.min(NODE_HEIGHT + NODE_GAP, (bottomLimit - y - 12) / Math.max(rows, 1)));
        int nodeHeight = rowHeight - NODE_GAP;
        nodeBoxes.clear();
        for (int c = 0; c < columns.size(); c++) {
            TreeLayout.Column column = columns.get(c);
            int x = left + c * (columnWidth + COLUMN_GAP);
            graphics.centeredText(font, Component.translatable("tree.skillcraft." + skill.id() + ".branch." + column.branch()),
                    x + columnWidth / 2, y, WHITE);
            int nodeY = y + 12;
            for (TreeNode node : column.nodes()) {
                NodeBox box = new NodeBox(node, x, nodeY, columnWidth, nodeHeight);
                nodeBoxes.add(box);
                drawNode(graphics, box, ranks, level);
                if (box.contains(mouseX, mouseY)) {
                    tooltip = nodeTooltip(node, ranks, level);
                }
                nodeY += rowHeight;
            }
        }
        if (tooltip != null) {
            graphics.setComponentTooltipForNextFrame(font, tooltip, mouseX, mouseY);
        }
    }

    private void drawNode(GuiGraphicsExtractor graphics, NodeBox box, Map<String, Integer> ranks, int level) {
        TreeNode node = box.node();
        int rank = ranks.getOrDefault(node.id(), 0);
        int pending = draft.pending(node.id());
        BuyResult check = treeRules.check(tree, ranks, level, node.id());
        int owned = rank - pending;
        // Advancement boxes: gold once owned (or lined up), blue while it can be bought, dark while locked.
        var sprite = rank > 0 ? VanillaSprites.NODE_OWNED
                : check == BuyResult.OK ? VanillaSprites.NODE_OPEN : VanillaSprites.NODE_LOCKED;
        boolean locked = sprite == VanillaSprites.NODE_LOCKED;
        int nameColour = locked ? GREY : WHITE;
        int softColour = locked ? DARK_GREY : 0xFFE0E0E0;
        int x = box.x();
        int y = box.y();
        int right = x + box.width();
        int bottom = y + box.height();
        VanillaSprites.draw(graphics, sprite, x, y, box.width(), box.height());
        boolean maxed = owned >= node.maxRank();
        if (maxed) {
            // Fully bought: tint the box green, so maxed nodes stand out from partly bought ones
            graphics.fill(x + 2, y + 2, right - 2, bottom - 2, 0x8832C832);
            graphics.outline(x, y, box.width(), box.height(), GREEN);
        } else if (pending > 0) {
            graphics.outline(x, y, box.width(), box.height(), YELLOW); // lined up, not yet confirmed
        }
        if (node.excludes().isPresent()) {
            graphics.fill(x + 2, y + 4, x + 4, bottom - 4, PURPLE); // one side of an either/or pair
        }
        // One line: the name, then the rank (or On/Off for an owned switchable perk (Replanter, Sawmill, Glassblower)) on the right.
        // The cost per rank is in the tooltip.
        String rankText;
        int rankColour;
        if (pending > 0) {
            rankText = rank + "/" + node.maxRank();
            rankColour = YELLOW;
        } else if (node.switchable() && owned > 0) {
            boolean on = isOn(node.id());
            rankText = Component.translatable(on ? "skillcraft.screen.tree.on" : "skillcraft.screen.tree.off").getString();
            rankColour = on ? GREEN : RED;
        } else if (maxed) {
            rankText = Component.translatable("skillcraft.screen.tree.max").getString();
            rankColour = GREEN;
        } else {
            rankText = rank + "/" + node.maxRank();
            rankColour = rank > 0 ? WHITE : softColour;
        }
        int rankWidth = font.width(rankText);
        String name = font.plainSubstrByWidth(Component.translatable(tree.translationKey(node.id())).getString(),
                box.width() - 16 - rankWidth);
        int textY = y + (box.height() - 8) / 2;
        graphics.text(font, name, x + 6, textY, nameColour);
        graphics.text(font, rankText, right - 6 - rankWidth, textY, rankColour);
    }

    private List<Component> capstoneTooltip(Capstone capstone, boolean unlocked) {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable(tree.translationKey(capstone.id())).withStyle(ChatFormatting.GOLD));
        lines.addAll(wrapped(Component.translatable(descriptionKey(capstone.id()),
                Descriptions.node(skill, capstone.id()))));
        lines.add(unlocked
                ? Component.translatable("skillcraft.screen.tree.unlocked").withStyle(ChatFormatting.GREEN)
                : Component.translatable("skillcraft.screen.tree.free_at", capstone.level()).withStyle(ChatFormatting.GRAY));
        return lines;
    }

    private List<Component> nodeTooltip(TreeNode node, Map<String, Integer> ranks, int level) {
        List<Component> lines = new ArrayList<>();
        int rank = ranks.getOrDefault(node.id(), 0);
        lines.add(Component.translatable(tree.translationKey(node.id())).withStyle(ChatFormatting.WHITE));
        lines.addAll(wrapped(Component.translatable(descriptionKey(node.id()),
                Descriptions.node(skill, node.id()))));
        lines.add(Component.translatable("skillcraft.screen.tree.rank", rank, node.maxRank(), node.costPerRank())
                .withStyle(ChatFormatting.GRAY));
        node.excludes().ifPresent(other -> lines.add(Component.translatable("skillcraft.screen.tree.either_or",
                Component.translatable(tree.translationKey(other))).withStyle(ChatFormatting.LIGHT_PURPLE)));
        MutableComponent name = Component.translatable(tree.translationKey(node.id()));
        BuyResult check = treeRules.check(tree, ranks, level, node.id());
        lines.add(switch (check) {
            case OK -> Component.translatable("skillcraft.screen.tree.click_to_add").withStyle(ChatFormatting.GREEN);
            case MAX_RANK -> Component.translatable("skillcraft.screen.tree.maxed").withStyle(ChatFormatting.GREEN);
            case LEVEL_TOO_LOW -> Component.translatable("skillcraft.tree.level_too_low", name,
                    Component.translatable(skill.translationKey()), node.minLevel()).withStyle(ChatFormatting.RED);
            case NEEDS_PARENT -> Component.translatable("skillcraft.tree.needs_parent", name,
                    Component.translatable(tree.translationKey(node.parent().orElseThrow()))).withStyle(ChatFormatting.RED);
            case LOCKED_BY_CHOICE -> Component.translatable("skillcraft.tree.locked_by_choice", name,
                    Component.translatable(tree.translationKey(node.excludes().orElseThrow()))).withStyle(ChatFormatting.RED);
            case NOT_ENOUGH_POINTS -> Component.translatable("skillcraft.tree.not_enough_points", name,
                    node.costPerRank(), Math.max(treeRules.pointsAvailable(tree, ranks, level), 0)).withStyle(ChatFormatting.RED);
            case UNKNOWN_NODE -> Component.empty();
        });
        if (draft.pending(node.id()) > 0) {
            lines.add(Component.translatable("skillcraft.screen.tree.right_click_remove").withStyle(ChatFormatting.YELLOW));
        } else if (node.switchable() && rank > 0) {
            lines.add(Component.translatable(isOn(node.id()) ? "skillcraft.screen.tree.right_click_off"
                    : "skillcraft.screen.tree.right_click_on").withStyle(ChatFormatting.YELLOW));
        }
        return lines;
    }

    private String descriptionKey(String id) {
        return tree.translationKey(id) + ".desc";
    }

    /** Long descriptions wrapped to a comfortable tooltip width, in grey. */
    private List<Component> wrapped(Component text) {
        List<Component> lines = new ArrayList<>();
        for (var line : font.getSplitter().splitLines(text, 200, net.minecraft.network.chat.Style.EMPTY)) {
            lines.add(Component.literal(line.getString()).withStyle(ChatFormatting.GRAY));
        }
        return lines;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) {
            return true;
        }
        Tab clickedTab = event.button() == InputConstants.MOUSE_BUTTON_LEFT ? tabAt(event.x(), event.y()) : null;
        if (clickedTab != null && minecraft != null) {
            if (clickedTab != tab) {
                minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0f));
                switchTo(clickedTab);
            }
            return true;
        }
        if (tab != Tab.TREE || minecraft == null) {
            return false;
        }
        for (NodeBox box : nodeBoxes) {
            if (!box.contains(event.x(), event.y())) {
                continue;
            }
            TreeNode node = box.node();
            Map<String, Integer> owned = ranks();
            boolean done;
            if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
                // Line a rank up; nothing is bought until Confirm.
                done = draft.add(node.id(), owned, level()).ok();
            } else if (event.button() == InputConstants.MOUSE_BUTTON_RIGHT) {
                // Take back a lined-up rank; with none lined up, switch an owned switchable perk (Replanter, Sawmill, Glassblower).
                done = draft.remove(node.id(), owned, level());
                if (!done && node.switchable() && owned.getOrDefault(node.id(), 0) > 0) {
                    ClientPlayNetworking.send(new TogglePerkPayload(skill.id(), node.id()));
                    done = true;
                }
            } else {
                return false;
            }
            minecraft.getSoundManager().play(done
                    ? SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0f)
                    : SimpleSoundInstance.forUI(SoundEvents.VILLAGER_NO, 1.0f, 0.4f));
            updateButtons();
            return true;
        }
        return false;
    }
}
