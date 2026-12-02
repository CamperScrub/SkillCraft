package com.camperscrub.skillcraft.network;

import com.camperscrub.skillcraft.SkillCraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Client → server: "switch this perk the other way" (Replanter, Sawmill, Glassblower). The server checks the
 * player owns it and that it can be switched.
 */
public record TogglePerkPayload(String skillId, String nodeId) implements CustomPacketPayload {

    public static final Type<TogglePerkPayload> TYPE = new Type<>(SkillCraft.id("toggle_perk"));
    public static final StreamCodec<RegistryFriendlyByteBuf, TogglePerkPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, TogglePerkPayload::skillId,
            ByteBufCodecs.STRING_UTF8, TogglePerkPayload::nodeId,
            TogglePerkPayload::new);

    @Override
    public Type<TogglePerkPayload> type() {
        return TYPE;
    }
}
