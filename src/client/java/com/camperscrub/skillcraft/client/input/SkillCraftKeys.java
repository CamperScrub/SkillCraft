package com.camperscrub.skillcraft.client.input;

import com.camperscrub.skillcraft.SkillCraft;
import com.camperscrub.skillcraft.network.ReadyAbilityPayload;
import com.camperscrub.skillcraft.network.UseActivePayload;
import com.camperscrub.skillcraft.network.VeinMinerKeyPayload;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.sdl.SDLScancode;

/**
 * SkillCraft's keybinds (under "SkillCraft" in Options › Controls) and what pressing them does.
 * Client thread only.
 */
public final class SkillCraftKeys {

    private final KeyMapping openSkills;
    private final KeyMapping readyAbility;
    private final KeyMapping veinMiner;
    private final KeyMapping useActive;
    private final Runnable openSkillsScreen;
    /** The Vein Miner key state last sent to the server. */
    private boolean veinMinerHeld;

    /** @param openSkillsScreen opens the skills screen when its key is pressed */
    public SkillCraftKeys(Runnable openSkillsScreen) {
        KeyMapping.Category category = KeyMapping.Category.register(SkillCraft.id("main"));
        this.openSkills = register("key.skillcraft.open_skills", SDLScancode.SDL_SCANCODE_K, category);
        this.readyAbility = register("key.skillcraft.ready_ability", SDLScancode.SDL_SCANCODE_R, category);
        this.veinMiner = register("key.skillcraft.vein_miner", SDLScancode.SDL_SCANCODE_GRAVE, category);
        this.useActive = register("key.skillcraft.use_active", SDLScancode.SDL_SCANCODE_V, category);
        this.openSkillsScreen = openSkillsScreen;
    }

    private static KeyMapping register(String name, int key, KeyMapping.Category category) {
        return KeyMappingHelper.registerKeyMapping(new KeyMapping(name, InputConstants.Type.KEYBOARD, key, category));
    }

    /** The key that readies the held tool's super ability, for the HUD's "Press R" hint. */
    public KeyMapping readyAbility() {
        return readyAbility;
    }

    /** The key that uses the held tool's V perk, for the HUD's "Press V" hint. */
    public KeyMapping useActive() {
        return useActive;
    }

    /** Call every client tick. */
    public void tick(Minecraft client) {
        if (client.player == null) {
            veinMinerHeld = false; // left the world: the server forgets it too
            return;
        }
        while (openSkills.consumeClick()) {
            openSkillsScreen.run();
        }
        while (readyAbility.consumeClick()) {
            ClientPlayNetworking.send(ReadyAbilityPayload.INSTANCE);
        }
        while (useActive.consumeClick()) {
            ClientPlayNetworking.send(UseActivePayload.INSTANCE);
        }
        // Vein Miner is held, not pressed: tell the server only when that changes.
        boolean held = veinMiner.isDown();
        if (held != veinMinerHeld) {
            veinMinerHeld = held;
            ClientPlayNetworking.send(new VeinMinerKeyPayload(held));
        }
    }
}
