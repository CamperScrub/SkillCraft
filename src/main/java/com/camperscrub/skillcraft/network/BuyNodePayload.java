package com.camperscrub.skillcraft.network;

import com.camperscrub.skillcraft.SkillCraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Client → server: "buy the next rank of this node". The server checks every rule itself, so a
 * modified client can't buy anything the rules don't allow.
 */
public record BuyNodePayload(String skillId, String nodeId) implements CustomPacketPayload {

    public static final Type<BuyNodePayload> TYPE = new Type<>(SkillCraft.id("buy_node"));
    public static final StreamCodec<RegistryFriendlyByteBuf, BuyNodePayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, BuyNodePayload::skillId,
            ByteBufCodecs.STRING_UTF8, BuyNodePayload::nodeId,
            BuyNodePayload::new);

    @Override
    public Type<BuyNodePayload> type() {
        return TYPE;
    }
}
