package com.camperscrub.skillcraft.client.input;

import com.camperscrub.skillcraft.SkillCraft;
import com.camperscrub.skillcraft.network.ReadyAbilityPayload;
import com.camperscrub.skillcraft.network.UseActivePayload;
import com.camperscrub.skillcraft.client.UltimineClient;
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
    private final KeyMapping ultimineKey;
    private final KeyMapping useActive;
    private final Runnable openSkillsScreen;
    private final UltimineClient ultimine;

    /** @param openSkillsScreen opens the skills screen when its key is pressed */
    public SkillCraftKeys(Runnable openSkillsScreen, UltimineClient ultimine) {
        KeyMapping.Category category = KeyMapping.Category.register(SkillCraft.id("main"));
        this.openSkills = register("key.skillcraft.open_skills", SDLScancode.SDL_SCANCODE_K, category);
        this.readyAbility = register("key.skillcraft.ready_ability", SDLScancode.SDL_SCANCODE_R, category);
        this.ultimineKey = register("key.skillcraft.ultimine", SDLScancode.SDL_SCANCODE_GRAVE, category);
        this.useActive = register("key.skillcraft.use_active", SDLScancode.SDL_SCANCODE_V, category);
        this.openSkillsScreen = openSkillsScreen;
        this.ultimine = ultimine;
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
            ultimine.tick(client, false); // left the world: the server forgets the key too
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
        // Ultimine is held, not pressed: it tells the server only when something changes.
        ultimine.tick(client, ultimineKey.isDown());
    }
}
