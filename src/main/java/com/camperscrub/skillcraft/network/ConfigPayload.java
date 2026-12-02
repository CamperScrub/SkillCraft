package com.camperscrub.skillcraft.network;

import com.camperscrub.skillcraft.SkillCraft;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Server → client: the server's {@code config/skillcraft.json}, so the HUD, skills screen and the
 * client's own break speed use the same numbers. Sent on join and after {@code /skillcraft reload}.
 */
public record ConfigPayload(String json) implements CustomPacketPayload {

    public static final Type<ConfigPayload> TYPE = new Type<>(SkillCraft.id("config"));
    public static final StreamCodec<ByteBuf, ConfigPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, ConfigPayload::json,
            ConfigPayload::new);

    @Override
    public Type<ConfigPayload> type() {
        return TYPE;
    }
}
