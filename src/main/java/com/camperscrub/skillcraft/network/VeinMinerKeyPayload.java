package com.camperscrub.skillcraft.network;

import com.camperscrub.skillcraft.SkillCraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client → server: the Vein Miner key (~ by default) was pressed ({@code held}) or let go. */
public record VeinMinerKeyPayload(boolean held) implements CustomPacketPayload {

    public static final Type<VeinMinerKeyPayload> TYPE = new Type<>(SkillCraft.id("vein_miner_key"));
    public static final StreamCodec<RegistryFriendlyByteBuf, VeinMinerKeyPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, VeinMinerKeyPayload::held,
            VeinMinerKeyPayload::new);

    @Override
    public Type<VeinMinerKeyPayload> type() {
        return TYPE;
    }
}
