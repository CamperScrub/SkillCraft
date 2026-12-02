package com.camperscrub.skillcraft.network;

import com.camperscrub.skillcraft.SkillCraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Client → server: "the player pressed the active key" (V by default). It carries no data; the
 * server looks at the held tool and runs that tool's active, if the player owns it.
 */
public record UseActivePayload() implements CustomPacketPayload {

    public static final UseActivePayload INSTANCE = new UseActivePayload();
    public static final Type<UseActivePayload> TYPE = new Type<>(SkillCraft.id("use_active"));
    public static final StreamCodec<RegistryFriendlyByteBuf, UseActivePayload> CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public Type<UseActivePayload> type() {
        return TYPE;
    }
}
