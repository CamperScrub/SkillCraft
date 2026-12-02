package com.camperscrub.skillcraft.client.hud;

import com.camperscrub.skillcraft.client.ClientClock;
import com.camperscrub.skillcraft.ability.AbilityDisplay;
import com.camperscrub.skillcraft.ability.AbilityMirror;
import com.camperscrub.skillcraft.ability.AbilityPhase;
import com.camperscrub.skillcraft.ability.AbilityTimings;
import com.camperscrub.skillcraft.ability.SuperAbility;
import com.camperscrub.skillcraft.data.PlayerSkills;
import com.camperscrub.skillcraft.data.SkillAttachments;
import com.camperscrub.skillcraft.data.PlayerTrees;
import com.camperscrub.skillcraft.feedback.SkillPalette;
import com.camperscrub.skillcraft.perk.ActiveCooldownMirror;
import com.camperscrub.skillcraft.perk.KeyActiveInfo;
import com.camperscrub.skillcraft.tree.SkillTrees;
import com.camperscrub.skillcraft.xp.XpCurve;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import java.util.Map;
import net.minecraft.world.item.Items;
import com.camperscrub.skillcraft.skill.Skill;

import java.util.List;
import java.util.Optional;

/**
 * The held tool's super ability, bottom-left: its slot, name and state, as in the mockup.
 * Ready shows "Press R"; Readied makes the slot glow; Active drains a bar; Cooldown greys out and
 * refills the bar and slot. Hidden if the held item has no ability or it isn't unlocked yet.
 *
 * <p>Above it, the tool's V perk if the player owns it, with its cooldown. Hidden while the chat
 * box is open; otherwise chat is moved up just enough to clear it (see {@link #chatOffset()}).
 */
public final class AbilityHud implements HudElement {

    private static final int MARGIN = 6;
    private static final int SLOT = 22;          // the same size as a hotbar slot
    private static final int ICON_INSET = 3;
    private static final int ICON_SIZE = 16;
    private static final int TEXT_GAP = 4;
    private static final int BAR_WIDTH = 62;
    private static final int BAR_HEIGHT = 3;

    private static final int WHITE = 0xFFFFFF;
    private static final int GREY = 0xAAAAAA;
    private static final int PALE = 0xE0E0E0;
    private static final int KEY_YELLOW = 0xFFFF55;
    private static final int FRAME = 0xFF000000;
    private static final int SLOT_FILL = 0xFF6F6F6F;
    private static final int BEVEL_LIGHT = 0xFF8B8B8B;
    private static final int BEVEL_DARK = 0xFF555555;

    private static final int PERK_GAP = 4;

    private final List<SuperAbility> abilities;
    private final AbilityMirror mirror;
    private final XpCurve curve;
    private final KeyMapping readyKey;
    private final ActiveCooldownMirror activeCooldowns;
    private final KeyMapping activeKey;
    /** How far up from the bottom of the screen this frame's HUD reaches: 0 when hidden. */
    private int reach;

    public AbilityHud(List<SuperAbility> abilities, AbilityMirror mirror, XpCurve curve, KeyMapping readyKey,
                      ActiveCooldownMirror activeCooldowns, KeyMapping activeKey) {
        this.abilities = List.copyOf(abilities);
        this.mirror = mirror;
        this.curve = curve;
        this.readyKey = readyKey;
        this.activeCooldowns = activeCooldowns;
        this.activeKey = activeKey;
    }

    /**
     * How many pixels the chat must move up so it doesn't overlap this frame's HUD (vanilla draws
     * chat upwards from 40 pixels above the bottom of the screen). 0 when the HUD is hidden.
     */
    public int chatOffset() {
        return Math.max(0, reach + 2 - VANILLA_CHAT_BOTTOM);
    }

    private static final int VANILLA_CHAT_BOTTOM = 40;

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        reach = 0;
        Minecraft client = Minecraft.getInstance();
        LocalPlayer player = client.player;
        if (player == null || client.gui.screen() instanceof ChatScreen) {
            return; // the chat box uses this corner while it's open
        }
        ItemStack held = player.getMainHandItem();
        Optional<SuperAbility> found = abilities.stream().filter(ability -> ability.isTool(held)).findFirst();
        if (found.isEmpty()) {
            return;
        }
        SuperAbility ability = found.get();
        long xp = player.getAttachedOrElse(SkillAttachments.PLAYER_SKILLS, PlayerSkills.EMPTY).xp(ability.skill());
        if (curve.levelForXp(xp) < AbilityTimings.UNLOCK_LEVEL) {
            return;
        }

        long now = ClientClock.now();
        AbilityMirror.Status status = mirror.status(ability.id(), now);
        SkillPalette palette = SkillPalette.of(ability.skill());
        int left = MARGIN;
        int top = graphics.guiHeight() - MARGIN - SLOT;
        drawSlot(graphics, held, status, palette, left, top, now);
        drawText(graphics, client.font, ability, status, palette, left + SLOT + TEXT_GAP, top);
        reach = MARGIN + SLOT;
        if (drawKeyActive(graphics, client.font, player, held, palette, left, top - PERK_GAP - SLOT, now)) {
            reach += PERK_GAP + SLOT;
        }
    }

    /** The V perk's slot shows the wooden version of its tool, so it reads apart from the ability above it. */
    private static final Map<Skill, Item> PERK_ICONS = Map.of(
            Skill.MINING, Items.WOODEN_PICKAXE,
            Skill.WOODCUTTING, Items.WOODEN_AXE,
            Skill.EXCAVATION, Items.WOODEN_SHOVEL,
            Skill.SWORDSMANSHIP, Items.WOODEN_SWORD);
    /** Built on first draw: an ItemStack can't be made while the mod is still starting up. */
    private static final Map<Skill, ItemStack> PERK_STACKS = new java.util.EnumMap<>(Skill.class);

    /**
     * The held tool's V perk (Detonate, Hurl, Ground Pound or Whirlwind), if the player owns it,
     * drawn like the super ability: a slot with a wooden tool, the name, then "Press V" when ready
     * or the time left and a grey bar refilling while it cools down.
     *
     * @return true if it was drawn
     */
    private boolean drawKeyActive(GuiGraphicsExtractor graphics, Font font, LocalPlayer player, ItemStack held,
                                  SkillPalette palette, int left, int top, long now) {
        Optional<KeyActiveInfo> found = KeyActiveInfo.ALL.stream().filter(info -> held.is(info.tools())).findFirst();
        if (found.isEmpty()) {
            return false;
        }
        KeyActiveInfo info = found.get();
        PlayerTrees trees = player.getAttachedOrElse(SkillAttachments.PLAYER_TREES, PlayerTrees.EMPTY);
        if (trees.rank(info.skill(), info.node()) == 0) {
            return false;
        }
        long ticksLeft = activeCooldowns.ticksLeft(info.key(), now);
        boolean cooling = ticksLeft > 0;
        float refilled = activeCooldowns.refilled(info.key(), now);

        // The slot, as the ability's: dimmed and filling back up while it cools down
        drawFrame(graphics, left, top);
        int iconLeft = left + ICON_INSET;
        int iconTop = top + ICON_INSET;
        graphics.item(PERK_STACKS.computeIfAbsent(info.skill(), skill -> new ItemStack(PERK_ICONS.get(skill))),
                iconLeft, iconTop);
        if (cooling) {
            graphics.nextStratum();
            graphics.fill(iconLeft, iconTop, iconLeft + ICON_SIZE, iconTop + ICON_SIZE, 0x70303030);
            int filled = Math.round(ICON_SIZE * refilled);
            graphics.fill(iconLeft, iconTop + ICON_SIZE - filled, iconLeft + ICON_SIZE, iconTop + ICON_SIZE, 0x60FFFFFF);
        }

        // Line 1: the name, then the time left while it cools down
        int x = left + SLOT + TEXT_GAP;
        MutableComponent line = Component.translatable(SkillTrees.of(info.skill()).translationKey(info.node()))
                .withColor(cooling ? GREY : WHITE);
        if (cooling) {
            long seconds = Math.ceilDiv(ticksLeft, AbilityTimings.TICKS_PER_SECOND);
            line.append(Component.literal(" " + AbilityTimings.minutesAndSeconds(seconds)).withColor(PALE));
        }
        graphics.text(font, line, x, top + 2, HudBar.argb(WHITE, 255), true);

        // Line 2: the key to press, or the cooldown bar
        if (cooling) {
            HudBar.draw(graphics, x, top + 14, BAR_WIDTH, BAR_HEIGHT, refilled, HudBar.Colours.GREY, 255);
        } else {
            graphics.text(font, Component.translatable("skillcraft.hud.press",
                            activeKey.getTranslatedKeyMessage().copy().withColor(KEY_YELLOW)).withColor(GREY),
                    x, top + 12, HudBar.argb(WHITE, 255), true);
        }
        return true;
    }

    /** A hotbar-style slot: black frame, grey fill and a bevel. */
    private static void drawFrame(GuiGraphicsExtractor graphics, int left, int top) {
        int right = left + SLOT;
        int bottom = top + SLOT;
        graphics.fill(left, top, right, bottom, FRAME);
        graphics.fill(left + 1, top + 1, right - 1, bottom - 1, SLOT_FILL);
        graphics.fill(left + 1, top + 1, right - 1, top + 2, BEVEL_LIGHT);
        graphics.fill(left + 1, top + 1, left + 2, bottom - 1, BEVEL_LIGHT);
        graphics.fill(left + 1, bottom - 2, right - 1, bottom - 1, BEVEL_DARK);
        graphics.fill(right - 2, top + 1, right - 1, bottom - 1, BEVEL_DARK);
    }

    private static void drawSlot(GuiGraphicsExtractor graphics, ItemStack held, AbilityMirror.Status status,
                                 SkillPalette palette, int left, int top, long now) {
        AbilityPhase phase = status.phase();
        int right = left + SLOT;
        int bottom = top + SLOT;
        if (phase == AbilityPhase.READIED) {
            // A glow that pulses about once a second while it waits to be used
            float pulse = 0.5f + 0.5f * Mth.sin(now * 0.3);
            graphics.fill(left - 2, top - 2, right + 2, bottom + 2, HudBar.argb(palette.fill(), 60 + Math.round(110 * pulse)));
        }
        drawFrame(graphics, left, top);
        if (phase == AbilityPhase.READIED || phase == AbilityPhase.ACTIVE) {
            graphics.outline(left + 1, top + 1, SLOT - 2, SLOT - 2, HudBar.argb(palette.fill(), 255));
        }

        int iconLeft = left + ICON_INSET;
        int iconTop = top + ICON_INSET;
        graphics.item(held, iconLeft, iconTop);
        if (phase == AbilityPhase.COOLDOWN) {
            // Over the item: dim it, then fill it back up from the bottom as the cooldown runs out
            graphics.nextStratum();
            graphics.fill(iconLeft, iconTop, iconLeft + ICON_SIZE, iconTop + ICON_SIZE, 0x70303030);
            int refilled = Math.round(ICON_SIZE * AbilityDisplay.barFill(status));
            graphics.fill(iconLeft, iconTop + ICON_SIZE - refilled, iconLeft + ICON_SIZE, iconTop + ICON_SIZE, 0x60FFFFFF);
        }
    }

    private void drawText(GuiGraphicsExtractor graphics, Font font, SuperAbility ability, AbilityMirror.Status status,
                          SkillPalette palette, int x, int top) {
        AbilityPhase phase = status.phase();
        boolean cooling = phase == AbilityPhase.COOLDOWN;

        // Line 1: the name, then the time left while active or cooling down
        MutableComponent line = ability.name().copy().withColor(cooling ? GREY : WHITE);
        String time = AbilityDisplay.timeLeft(status);
        if (!time.isEmpty()) {
            line.append(Component.literal(" " + time).withColor(cooling ? PALE : palette.light()));
        }
        graphics.text(font, line, x, top + 2, HudBar.argb(WHITE, 255), true);

        // Line 2: what to do next, or the bar
        int lineTwo = top + 12;
        switch (phase) {
            case READY -> graphics.text(font, Component.translatable("skillcraft.hud.press",
                            readyKey.getTranslatedKeyMessage().copy().withColor(KEY_YELLOW)).withColor(GREY),
                    x, lineTwo, HudBar.argb(WHITE, 255), true);
            case READIED -> graphics.text(font, Component.translatable("skillcraft.hud.activate." + ability.id())
                    .withColor(palette.light()), x, lineTwo, HudBar.argb(WHITE, 255), true);
            case ACTIVE, COOLDOWN -> HudBar.draw(graphics, x, top + 14, BAR_WIDTH, BAR_HEIGHT,
                    AbilityDisplay.barFill(status), cooling ? HudBar.Colours.GREY : HudBar.Colours.of(palette), 255);
        }
    }
}
