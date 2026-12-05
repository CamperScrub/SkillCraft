package com.camperscrub.skillcraft.network;

import com.camperscrub.skillcraft.SkillCraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Client → server: the Ultimine key (` by default) state. {@code held} is whether it's down,
 * {@code shape} the chosen shape's index and {@code face} the face of the block being looked at
 * (a direction's 3D data value). The server treats both numbers as untrusted and wraps them.
 */
public record UltimineStatePayload(boolean held, int shape, int face) implements CustomPacketPayload {

    public static final Type<UltimineStatePayload> TYPE = new Type<>(SkillCraft.id("ultimine_state"));
    public static final StreamCodec<RegistryFriendlyByteBuf, UltimineStatePayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, UltimineStatePayload::held,
            ByteBufCodecs.VAR_INT, UltimineStatePayload::shape,
            ByteBufCodecs.VAR_INT, UltimineStatePayload::face,
            UltimineStatePayload::new);

    @Override
    public Type<UltimineStatePayload> type() {
        return TYPE;
    }
}
