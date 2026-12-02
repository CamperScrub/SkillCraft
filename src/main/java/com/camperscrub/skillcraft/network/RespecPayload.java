package com.camperscrub.skillcraft.network;

import com.camperscrub.skillcraft.SkillCraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client → server: "reset this skill's tree". The server takes the levels and refunds the points. */
public record RespecPayload(String skillId) implements CustomPacketPayload {

    public static final Type<RespecPayload> TYPE = new Type<>(SkillCraft.id("respec"));
    public static final StreamCodec<RegistryFriendlyByteBuf, RespecPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, RespecPayload::skillId,
            RespecPayload::new);

    @Override
    public Type<RespecPayload> type() {
        return TYPE;
    }
}
