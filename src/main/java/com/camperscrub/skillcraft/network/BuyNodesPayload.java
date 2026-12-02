package com.camperscrub.skillcraft.network;

import com.camperscrub.skillcraft.SkillCraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.List;

/**
 * Client → server: the ranks the player lined up on the tree screen and then confirmed, in the
 * order they picked them (a node id once per rank). The server buys them one by one with every
 * rule checked, stopping at the first that fails.
 */
public record BuyNodesPayload(String skillId, List<String> nodeIds) implements CustomPacketPayload {

    /** More than a whole tree's worth of ranks is never needed. */
    public static final int MAX_RANKS = 64;

    public static final Type<BuyNodesPayload> TYPE = new Type<>(SkillCraft.id("buy_nodes"));
    public static final StreamCodec<RegistryFriendlyByteBuf, BuyNodesPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, BuyNodesPayload::skillId,
            ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list(MAX_RANKS)), BuyNodesPayload::nodeIds,
            BuyNodesPayload::new);

    @Override
    public Type<BuyNodesPayload> type() {
        return TYPE;
    }
}
