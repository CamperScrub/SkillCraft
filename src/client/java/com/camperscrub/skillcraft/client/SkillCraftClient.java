package com.camperscrub.skillcraft.client;

import com.camperscrub.skillcraft.xp.ConfiguredXpCurve;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.network.ActiveCooldownPayload;
import com.camperscrub.skillcraft.network.ConfigPayload;
import com.camperscrub.skillcraft.perk.ActiveCooldownMirror;
import com.camperscrub.skillcraft.SkillCraft;
import com.camperscrub.skillcraft.ability.AbilityMirror;
import com.camperscrub.skillcraft.ability.SuperAbilities;
import com.camperscrub.skillcraft.client.hud.AbilityHud;
import com.camperscrub.skillcraft.client.hud.LevelUpToasts;
import com.camperscrub.skillcraft.client.hud.XpBarHud;
import com.camperscrub.skillcraft.client.particle.BloodDropParticle;
import com.camperscrub.skillcraft.client.screen.SkillsScreen;
import com.camperscrub.skillcraft.data.PlayerSkills;
import com.camperscrub.skillcraft.data.SkillAttachments;
import com.camperscrub.skillcraft.network.ReadyAbilityPayload;
import com.camperscrub.skillcraft.network.UseActivePayload;
import com.camperscrub.skillcraft.network.VeinMinerKeyPayload;
import com.camperscrub.skillcraft.particle.SkillCraftParticles;
import com.camperscrub.skillcraft.tree.SkillPointRules;
import com.camperscrub.skillcraft.tree.TreeRules;
import com.camperscrub.skillcraft.xp.LinearTailSettings;
import com.camperscrub.skillcraft.xp.LinearTailXpCurve;
import com.camperscrub.skillcraft.xp.XpChangeTracker;
import com.camperscrub.skillcraft.xp.XpCurve;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import org.lwjgl.sdl.SDLScancode;


/** Client-side composition root: everything that only exists on the player's computer. */
public class SkillCraftClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        // Shared logic (later the server will send its curve settings instead of using the defaults)
        XpCurve curve = new ConfiguredXpCurve();
        SkillPointRules pointRules = new SkillPointRules();
        TreeRules treeRules = new TreeRules(pointRules);
        XpChangeTracker tracker = new XpChangeTracker();
        LevelUpToasts levelUpToasts = new LevelUpToasts(curve, pointRules);

        // Keybinds (shown under "SkillCraft" in Options > Controls)
        KeyMapping.Category category = KeyMapping.Category.register(SkillCraft.id("main"));
        KeyMapping openSkills = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.skillcraft.open_skills", InputConstants.Type.KEYBOARD, SDLScancode.SDL_SCANCODE_K, category));
        KeyMapping readyAbility = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.skillcraft.ready_ability", InputConstants.Type.KEYBOARD, SDLScancode.SDL_SCANCODE_R, category));
        KeyMapping veinMiner = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.skillcraft.vein_miner", InputConstants.Type.KEYBOARD, SDLScancode.SDL_SCANCODE_GRAVE, category));
        KeyMapping useActive = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.skillcraft.use_active", InputConstants.Type.KEYBOARD, SDLScancode.SDL_SCANCODE_V, category));
        boolean[] veinMinerHeld = {false}; // last state sent to the server

        // Super abilities: client copy of the server's ability phases, and the break speed boost
        AbilityMirror abilityMirror = new AbilityMirror();
        new ClientAbilities(SuperAbilities.ALL, abilityMirror).register();
        ActiveCooldownMirror activeCooldowns = new ActiveCooldownMirror();
        // Handlers run on the client thread.
        ClientPlayNetworking.registerGlobalReceiver(ActiveCooldownPayload.TYPE, (payload, context) ->
                activeCooldowns.update(payload.active(), context.client().level.getGameTime(),
                        payload.ticksLeft(), payload.totalTicks()));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> activeCooldowns.clear());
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
            if (client.player == null) {
                tracker.reset(); // left the world
                veinMinerHeld[0] = false;
                return;
            }
            tracker.tick(client.player.getAttachedOrElse(SkillAttachments.PLAYER_SKILLS, PlayerSkills.EMPTY));

            while (openSkills.consumeClick()) {
                client.gui.setScreen(new SkillsScreen(curve, treeRules));
            }
            while (readyAbility.consumeClick()) {
                ClientPlayNetworking.send(ReadyAbilityPayload.INSTANCE);
            }
            while (useActive.consumeClick()) {
                ClientPlayNetworking.send(UseActivePayload.INSTANCE);
            }
            // Vein Miner is held, not pressed: tell the server only when that changes.
            boolean held = veinMiner.isDown();
            if (held != veinMinerHeld[0]) {
                veinMinerHeld[0] = held;
                ClientPlayNetworking.send(new VeinMinerKeyPayload(held));
            }
        });

        // HUD: the XP bar, with vanilla's boss bars moved down while it's showing
        XpBarHud xpBar = new XpBarHud(tracker, curve);

        HudElementRegistry.replaceElement(VanillaHudElements.BOSS_BAR, original -> (graphics, deltaTracker) -> {
            graphics.pose().pushMatrix();
            graphics.pose().translate(0, xpBar.verticalSpaceUsed());
            original.extractRenderState(graphics, deltaTracker);
            graphics.pose().popMatrix();
        });

        HudElementRegistry.attachElementAfter(VanillaHudElements.BOSS_BAR, SkillCraft.id("xp_bar"), xpBar);

        // HUD: the held tool's ability, bottom-left
        AbilityHud abilityHud = new AbilityHud(SuperAbilities.ALL, abilityMirror, curve, readyAbility,
                activeCooldowns, useActive);
        HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR, SkillCraft.id("ability"), abilityHud);
        // Chat shares the bottom-left corner: lift it just clear of the ability HUD while that shows.
        HudElementRegistry.replaceElement(VanillaHudElements.CHAT, original -> (graphics, deltaTracker) -> {
            int lift = abilityHud.chatOffset();
            graphics.pose().pushMatrix();
            graphics.pose().translate(0, -lift);
            original.extractRenderState(graphics, deltaTracker);
            graphics.pose().popMatrix();
        });
    }
}
