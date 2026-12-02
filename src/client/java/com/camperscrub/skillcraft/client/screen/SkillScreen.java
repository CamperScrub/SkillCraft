package com.camperscrub.skillcraft.client.screen;

import com.camperscrub.skillcraft.ability.AbilityTimings;
import com.camperscrub.skillcraft.ability.SuperAbilities;
import com.camperscrub.skillcraft.ability.SuperAbility;
import com.camperscrub.skillcraft.client.hud.SkillIcons;
import com.camperscrub.skillcraft.data.PerkToggles;
import com.camperscrub.skillcraft.data.PlayerSkills;
import com.camperscrub.skillcraft.data.PlayerTrees;
import com.camperscrub.skillcraft.data.SkillAttachments;
import com.camperscrub.skillcraft.feedback.Numbers;
import com.camperscrub.skillcraft.feedback.PassiveSummary;
import com.camperscrub.skillcraft.feedback.SkillPalette;
import com.camperscrub.skillcraft.feedback.SkillStyle;
import com.camperscrub.skillcraft.network.BuyNodePayload;
import com.camperscrub.skillcraft.network.RespecPayload;
import com.camperscrub.skillcraft.network.TogglePerkPayload;
import com.camperscrub.skillcraft.perk.TreeAbilityTuning;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.skill.swordsmanship.Hemorrhage;
import com.camperscrub.skillcraft.tree.BuyResult;
import com.camperscrub.skillcraft.tree.Capstone;
import com.camperscrub.skillcraft.tree.SkillTree;
import com.camperscrub.skillcraft.tree.SkillTrees;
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
 *   button. Click a node to buy its next rank; right-click an owned switchable perk (Sawmill,
 *   Glassblower) to switch it off or on. The server checks everything; this page only shows
 *   what the synced data says.</li>
 * </ul>
 */
public final class SkillScreen extends Screen {

    private enum Tab { OVERVIEW, TREE }

    private static final int MAX_PANEL_WIDTH = 430;
    private static final int TOP = 8;
    private static final int COLUMN_GAP = 8;
    private static final int NODE_HEIGHT = 22;
    private static final int NODE_GAP = 3;
    private static final int CAPSTONE_HEIGHT = 20;
    private static final long CONFIRM_MILLIS = 3000;

    private static final int WHITE = SkillsScreen.WHITE;
    private static final int GREY = SkillsScreen.GREY;
    private static final int DARK_GREY = SkillsScreen.DARK_GREY;
    private static final int GREEN = SkillsScreen.GREEN;
    private static final int GOLD = 0xFFF2C12E;
    private static final int RED = 0xFFE05050;
    private static final int PURPLE = 0xFFB57CF0;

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
    private Button respecButton;
    private long respecArmedUntil;

    public SkillScreen(Screen parent, Skill skill, XpCurve curve, TreeRules treeRules) {
        super(SkillStyle.name(skill));
        this.parent = parent;
        this.skill = skill;
        this.tree = SkillTrees.of(skill);
        this.curve = curve;
        this.treeRules = treeRules;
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
        Button overview = addRenderableWidget(Button.builder(Component.translatable("skillcraft.screen.tab.overview"),
                button -> switchTo(Tab.OVERVIEW)).bounds(right - 170, TOP, 82, 20).build());
        Button treeTab = addRenderableWidget(Button.builder(Component.translatable("skillcraft.screen.tab.tree"),
                button -> switchTo(Tab.TREE)).bounds(right - 84, TOP, 84, 20).build());
        overview.active = tab != Tab.OVERVIEW;
        treeTab.active = tab != Tab.TREE;
        respecButton = null;
        if (tab == Tab.TREE) {
            respecButton = addRenderableWidget(Button.builder(respecLabel(), button -> respec())
                    .bounds(width / 2 - 80, height - 26, 160, 20).build());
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
                : Component.translatable("skillcraft.screen.respec", TreeRules.RESPEC_LEVEL_COST);
    }

    /** Respec needs two clicks within 3 seconds, so it can't happen by accident. */
    private void respec() {
        long now = Util.getMillis();
        if (now < respecArmedUntil) {
            ClientPlayNetworking.send(new RespecPayload(skill.id()));
            respecArmedUntil = 0;
        } else {
            respecArmedUntil = now + CONFIRM_MILLIS;
        }
    }

    @Override
    public void tick() {
        if (respecButton != null) {
            respecButton.setMessage(respecLabel());
            respecButton.active = !ranks().isEmpty();
        }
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
        if (tab == Tab.OVERVIEW) {
            drawOverview(graphics, left, TOP + 30);
        } else {
            drawTree(graphics, left, TOP + 30, mouseX, mouseY);
        }
    }

    private void drawOverview(GuiGraphicsExtractor graphics, int left, int top) {
        int widthAvailable = panelWidth();
        SkillPalette palette = SkillPalette.of(skill);
        int light = 0xFF000000 | palette.light();
        long xp = xp();
        int level = level();
        int y = top;

        graphics.fill(left, y - 4, left + widthAvailable, height - 8, SkillsScreen.PANEL);
        int x = left + 8;
        int inner = widthAvailable - 16;

        // Level and XP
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
        y += 11;
        Optional<Capstone> next = tree.capstones().stream().filter(c -> level < c.level()).findFirst();
        Component milestone = next
                .<Component>map(c -> Component.translatable("skillcraft.screen.overview.milestone", c.level(),
                        Component.translatable(tree.translationKey(c.id())).withStyle(ChatFormatting.GOLD)))
                .orElse(Component.translatable("skillcraft.screen.overview.all_milestones"));
        graphics.text(font, milestone, x, y, GREY);
        y += 16;

        // Passives
        graphics.text(font, Component.translatable("skillcraft.screen.overview.passives"), x, y, WHITE);
        y += 11;
        for (PassiveSummary passive : PassiveSummary.of(skill)) {
            MutableComponent name = Component.translatable(passive.nameKey());
            Component now = level < passive.unlockLevel()
                    ? Component.translatable("skillcraft.screen.overview.unlocks_at", passive.unlockLevel())
                    : Component.literal(passive.value().apply(level));
            graphics.text(font, name.copy().append(": "), x + 4, y, light);
            graphics.text(font, now, x + 4 + font.width(name) + font.width(": "), y, WHITE);
            y += 10;
            Component nextStep = passive.nextStep(level, curve.maxLevel())
                    .<Component>map(step -> Component.translatable("skillcraft.screen.overview.next", step.value(), step.level()))
                    .orElse(Component.translatable("skillcraft.screen.overview.best"));
            graphics.text(font, nextStep, x + 12, y, DARK_GREY);
            y += 13;
        }

        // Super ability
        y += 3;
        SuperAbility ability = SuperAbilities.ALL.stream().filter(a -> a.skill() == skill).findFirst().orElseThrow();
        graphics.text(font, Component.translatable("skillcraft.screen.overview.ability"), x, y, WHITE);
        y += 11;
        graphics.text(font, ability.name().copy().withStyle(style -> style.withColor(light)), x + 4, y, light);
        y += 10;
        if (level < AbilityTimings.UNLOCK_LEVEL) {
            graphics.text(font, Component.translatable("skillcraft.screen.overview.unlocks_at", AbilityTimings.UNLOCK_LEVEL),
                    x + 12, y, DARK_GREY);
            return;
        }
        Map<String, Integer> ranks = ranks();
        int seconds = AbilityTimings.durationSeconds(level) + TreeAbilityTuning.EXTRA_SECONDS_PER_RANK
                * ranks.getOrDefault(TreeAbilityTuning.extendedNode(skill), 0);
        boolean mastered = tree.capstone(TreeAbilityTuning.MASTERY).map(c -> c.unlockedAt(level)).orElse(false);
        long cooldown = Math.round(AbilityTimings.COOLDOWN_SECONDS * TreeAbilityTuning.cooldownMultiplier(
                ranks.getOrDefault(TreeAbilityTuning.QUICK_RECOVERY, 0), mastered));
        graphics.text(font, Component.translatable("skillcraft.screen.overview.timing", seconds,
                AbilityTimings.minutesAndSeconds(cooldown)), x + 12, y, GREY);
        y += 10;
        graphics.text(font, growingEffect(level), x + 12, y, GREY);
        y += 10;
        graphics.text(font, Component.translatable("skillcraft.screen.overview.ready_key",
                Component.keybind("key.skillcraft.ready_ability").withStyle(ChatFormatting.WHITE)), x + 12, y, DARK_GREY);
    }

    private Component growingEffect(int level) {
        if (skill == Skill.SWORDSMANSHIP) {
            return Component.translatable("skillcraft.screen.overview.hemorrhage",
                    Numbers.percent(Hemorrhage.bonusDamage(level)), Hemorrhage.maxStacks(level));
        }
        return Component.translatable("skillcraft.ability.bonus_yield", AbilityTimings.steps(level) * 5);
    }

    private void drawTree(GuiGraphicsExtractor graphics, int left, int top, int mouseX, int mouseY) {
        int panelWidth = panelWidth();
        int level = level();
        Map<String, Integer> ranks = ranks();
        int available = treeRules.pointsAvailable(tree, ranks, level);
        int spent = treeRules.pointsSpent(tree, ranks);

        graphics.centeredText(font, Component.translatable("skillcraft.screen.tree.points",
                Math.max(available, 0), spent, tree.totalCost()), width / 2, top, available > 0 ? GREEN : GREY);

        // Milestone track
        int y = top + 13;
        List<Capstone> capstones = tree.capstones();
        int capWidth = (panelWidth - (capstones.size() - 1) * 4) / capstones.size();
        List<Component> tooltip = null;
        for (int i = 0; i < capstones.size(); i++) {
            Capstone capstone = capstones.get(i);
            int x = left + i * (capWidth + 4);
            boolean unlocked = capstone.unlockedAt(level);
            graphics.fill(x, y, x + capWidth, y + CAPSTONE_HEIGHT, SkillsScreen.PANEL);
            graphics.outline(x, y, capWidth, CAPSTONE_HEIGHT, unlocked ? GOLD : 0xFF444444);
            String name = font.plainSubstrByWidth(Component.translatable(tree.translationKey(capstone.id())).getString(),
                    capWidth - 6);
            graphics.text(font, name, x + 3, y + 2, unlocked ? GOLD : DARK_GREY);
            graphics.text(font, Component.translatable("skillcraft.screen.tree.at_level", capstone.level()), x + 3, y + 11,
                    unlocked ? GREY : DARK_GREY);
            if (mouseX >= x && mouseX < x + capWidth && mouseY >= y && mouseY < y + CAPSTONE_HEIGHT) {
                tooltip = capstoneTooltip(capstone, unlocked);
            }
        }

        // Branch columns
        y += CAPSTONE_HEIGHT + 8;
        List<TreeLayout.Column> columns = TreeLayout.columns(tree);
        int columnWidth = (panelWidth - (columns.size() - 1) * COLUMN_GAP) / columns.size();
        int bottomLimit = height - 32;
        int rows = TreeLayout.tallest(columns);
        int rowHeight = Math.max(12, Math.min(NODE_HEIGHT + NODE_GAP, (bottomLimit - y - 12) / Math.max(rows, 1)));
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
        BuyResult check = treeRules.check(tree, ranks, level, node.id());
        SkillPalette palette = SkillPalette.of(skill);
        int border;
        int nameColour;
        if (rank >= node.maxRank()) {
            border = GOLD;
            nameColour = GOLD;
        } else if (check == BuyResult.OK) {
            border = WHITE;
            nameColour = WHITE;
        } else if (rank > 0) {
            border = 0xFF000000 | palette.light();
            nameColour = 0xFF000000 | palette.light();
        } else if (check == BuyResult.LOCKED_BY_CHOICE) {
            border = 0xFF552222;
            nameColour = DARK_GREY;
        } else {
            border = 0xFF444444;
            nameColour = DARK_GREY;
        }
        int x = box.x();
        int y = box.y();
        int right = x + box.width();
        int bottom = y + box.height();
        graphics.fill(x, y, right, bottom, rank > 0 ? (0x66000000 | palette.track()) : SkillsScreen.PANEL);
        graphics.outline(x, y, box.width(), box.height(), border);
        if (node.excludes().isPresent()) {
            graphics.fill(x, y + 1, x + 2, bottom - 1, PURPLE); // one side of an either/or pair
        }
        String name = font.plainSubstrByWidth(Component.translatable(tree.translationKey(node.id())).getString(),
                box.width() - 30);
        graphics.text(font, name, x + 5, y + 3, nameColour);
        String rankText = rank + "/" + node.maxRank();
        graphics.text(font, rankText, right - 4 - font.width(rankText), y + 3, rank > 0 ? WHITE : DARK_GREY);
        if (box.height() >= 20) {
            Component detail = node.switchable() && rank > 0
                    ? Component.translatable(isOn(node.id()) ? "skillcraft.screen.tree.on" : "skillcraft.screen.tree.off")
                    : Component.translatable("skillcraft.screen.tree.cost", node.costPerRank());
            int colour = node.switchable() && rank > 0 ? (isOn(node.id()) ? GREEN : RED) : DARK_GREY;
            graphics.text(font, detail, x + 5, y + 12, colour);
        }
    }

    private List<Component> capstoneTooltip(Capstone capstone, boolean unlocked) {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable(tree.translationKey(capstone.id())).withStyle(ChatFormatting.GOLD));
        lines.addAll(wrapped(Component.translatable(descriptionKey(capstone.id()))));
        lines.add(unlocked
                ? Component.translatable("skillcraft.screen.tree.unlocked").withStyle(ChatFormatting.GREEN)
                : Component.translatable("skillcraft.screen.tree.free_at", capstone.level()).withStyle(ChatFormatting.GRAY));
        return lines;
    }

    private List<Component> nodeTooltip(TreeNode node, Map<String, Integer> ranks, int level) {
        List<Component> lines = new ArrayList<>();
        int rank = ranks.getOrDefault(node.id(), 0);
        lines.add(Component.translatable(tree.translationKey(node.id())).withStyle(ChatFormatting.WHITE));
        lines.addAll(wrapped(Component.translatable(descriptionKey(node.id()))));
        lines.add(Component.translatable("skillcraft.screen.tree.rank", rank, node.maxRank(), node.costPerRank())
                .withStyle(ChatFormatting.GRAY));
        node.excludes().ifPresent(other -> lines.add(Component.translatable("skillcraft.screen.tree.either_or",
                Component.translatable(tree.translationKey(other))).withStyle(ChatFormatting.LIGHT_PURPLE)));
        MutableComponent name = Component.translatable(tree.translationKey(node.id()));
        BuyResult check = treeRules.check(tree, ranks, level, node.id());
        lines.add(switch (check) {
            case OK -> Component.translatable("skillcraft.screen.tree.click_to_buy").withStyle(ChatFormatting.GREEN);
            case MAX_RANK -> Component.translatable("skillcraft.screen.tree.maxed").withStyle(ChatFormatting.GOLD);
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
        if (node.switchable() && rank > 0) {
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
        if (tab != Tab.TREE || minecraft == null) {
            return false;
        }
        for (NodeBox box : nodeBoxes) {
            if (!box.contains(event.x(), event.y())) {
                continue;
            }
            TreeNode node = box.node();
            if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
                ClientPlayNetworking.send(new BuyNodePayload(skill.id(), node.id()));
            } else if (event.button() == InputConstants.MOUSE_BUTTON_RIGHT && node.switchable() && ranks().getOrDefault(node.id(), 0) > 0) {
                ClientPlayNetworking.send(new TogglePerkPayload(skill.id(), node.id()));
            } else {
                return false;
            }
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0f));
            return true;
        }
        return false;
    }
}
