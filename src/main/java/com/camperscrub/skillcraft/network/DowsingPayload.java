package com.camperscrub.skillcraft.network;

import com.camperscrub.skillcraft.SkillCraft;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.List;

/** Server → client: the suspicious blocks Dowsing should show right now. An empty list clears them. */
public record DowsingPayload(List<BlockPos> blocks) implements CustomPacketPayload {

    public static final Type<DowsingPayload> TYPE = new Type<>(SkillCraft.id("dowsing"));
    public static final StreamCodec<ByteBuf, DowsingPayload> CODEC =
            BlockPos.STREAM_CODEC.apply(ByteBufCodecs.list()).map(DowsingPayload::new, DowsingPayload::blocks);

    @Override
    public Type<DowsingPayload> type() {
        return TYPE;
    }
}
