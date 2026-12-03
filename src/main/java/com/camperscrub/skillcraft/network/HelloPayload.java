package com.camperscrub.skillcraft.network;

import com.camperscrub.skillcraft.SkillCraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Client → server as it joins: which network protocol and mod version it has (see
 * {@link VersionCheck}). Never change this payload's shape, or old and new versions can't tell
 * each other apart.
 */
public record HelloPayload(int protocol, String version) implements CustomPacketPayload {

    public static final Type<HelloPayload> TYPE = new Type<>(SkillCraft.id("hello"));
    public static final StreamCodec<RegistryFriendlyByteBuf, HelloPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, HelloPayload::protocol,
            ByteBufCodecs.STRING_UTF8, HelloPayload::version,
            HelloPayload::new);

    @Override
    public Type<HelloPayload> type() {
        return TYPE;
    }
}
