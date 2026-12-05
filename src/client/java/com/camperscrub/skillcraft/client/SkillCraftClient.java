package com.camperscrub.skillcraft.client;

import com.camperscrub.skillcraft.SkillCraft;
import com.camperscrub.skillcraft.ability.AbilityMirror;
import com.camperscrub.skillcraft.ability.SuperAbilities;
import com.camperscrub.skillcraft.client.hud.AbilityHud;
import com.camperscrub.skillcraft.client.hud.LevelUpToasts;
import com.camperscrub.skillcraft.client.hud.XpBarHud;
import com.camperscrub.skillcraft.client.input.SkillCraftKeys;
import com.camperscrub.skillcraft.client.particle.BloodDropParticle;
import com.camperscrub.skillcraft.client.screen.SkillsScreen;
import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.data.PlayerSkills;
import com.camperscrub.skillcraft.data.SkillAttachments;
import com.camperscrub.skillcraft.network.ActiveCooldownPayload;
import com.camperscrub.skillcraft.network.ConfigPayload;
import com.camperscrub.skillcraft.network.HelloPayload;
import com.camperscrub.skillcraft.network.VersionCheck;
import com.camperscrub.skillcraft.particle.SkillCraftParticles;
import com.camperscrub.skillcraft.perk.ActiveCooldownMirror;
import com.camperscrub.skillcraft.tree.SkillPointRules;
import com.camperscrub.skillcraft.tree.TreeRules;
import com.camperscrub.skillcraft.xp.ConfiguredXpCurve;
import com.camperscrub.skillcraft.xp.XpChangeTracker;
import com.camperscrub.skillcraft.xp.XpCurve;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;

import java.util.function.IntSupplier;

/** Client-side composition root: everything that only exists on the player's computer. */
public class SkillCraftClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientClock.register();
        // Shared logic. The curve follows the config, which the server sends on join.
        XpCurve curve = new ConfiguredXpCurve();
        SkillPointRules pointRules = new SkillPointRules();
        TreeRules treeRules = new TreeRules(pointRules);
        XpChangeTracker tracker = new XpChangeTracker();
        LevelUpToasts levelUpToasts = new LevelUpToasts(curve, pointRules);
        UltimineClient ultimine = new UltimineClient();
        ultimine.register();
        SkillCraftKeys keys = new SkillCraftKeys(
                () -> Minecraft.getInstance().gui.setScreen(new SkillsScreen(curve, treeRules)), ultimine);

        // Super abilities: client copy of the server's ability phases, and the break speed boost
        AbilityMirror abilityMirror = new AbilityMirror();
        new ClientAbilities(SuperAbilities.ALL, abilityMirror).register();
        ActiveCooldownMirror activeCooldowns = new ActiveCooldownMirror();
        // Handlers run on the client thread.
        ClientPlayNetworking.registerGlobalReceiver(ActiveCooldownPayload.TYPE, (payload, context) ->
                activeCooldowns.update(payload.active(), ClientClock.now(),
                        payload.ticksLeft(), payload.totalTicks()));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> activeCooldowns.clear());
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            if (ClientPlayNetworking.canSend(HelloPayload.TYPE)) {
                ClientPlayNetworking.send(new HelloPayload(VersionCheck.PROTOCOL, VersionCheck.modVersion()));
            }
        });
        // The server's config, so screens and the client's break speed match it. Back to the
        // defaults on leaving: the next server sends its own.
        ClientPlayNetworking.registerGlobalReceiver(ConfigPayload.TYPE, (payload, context) -> Config.apply(payload.json()));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> Config.reset());
        new OreSenseRenderer().register();
        new DowsingRenderer().register();
        ParticleProviderRegistry.getInstance().register(SkillCraftParticles.BLOOD_DROP, BloodDropParticle.Provider::new);

        // Every client tick: watch for XP gains and handle key presses
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            levelUpToasts.tick(client);
            keys.tick(client);
            if (client.player == null) {
                tracker.reset(); // left the world
            } else {
                tracker.tick(client.player.getAttachedOrElse(SkillAttachments.PLAYER_SKILLS, PlayerSkills.EMPTY));
            }
        });

        // HUD: the XP bar, with vanilla's boss bars moved down while it's showing
        XpBarHud xpBar = new XpBarHud(tracker, curve);
        HudElementRegistry.replaceElement(VanillaHudElements.BOSS_BAR, original -> shifted(original, xpBar::verticalSpaceUsed));
        HudElementRegistry.attachElementAfter(VanillaHudElements.BOSS_BAR, SkillCraft.id("xp_bar"), xpBar);

        // HUD: the held tool's ability, bottom-left. Chat shares that corner, so it's lifted just
        // clear of the ability HUD while that shows.
        AbilityHud abilityHud = new AbilityHud(SuperAbilities.ALL, abilityMirror, curve, keys.readyAbility(),
                activeCooldowns, keys.useActive());
        HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR, SkillCraft.id("ability"), abilityHud);
        HudElementRegistry.attachElementAfter(VanillaHudElements.CROSSHAIR, SkillCraft.id("ultimine"), ultimine::extractRenderState);
        HudElementRegistry.replaceElement(VanillaHudElements.CHAT, original -> shifted(original, () -> -abilityHud.chatOffset()));
    }

    /** A vanilla HUD element drawn {@code dy} pixels lower (higher if negative) than usual. */
    private static HudElement shifted(HudElement original, IntSupplier dy) {
        return (graphics, deltaTracker) -> {
            graphics.pose().pushMatrix();
            graphics.pose().translate(0, dy.getAsInt());
            original.extractRenderState(graphics, deltaTracker);
            graphics.pose().popMatrix();
        };
    }
}
