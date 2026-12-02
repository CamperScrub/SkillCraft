package com.camperscrub.skillcraft.network;

import com.camperscrub.skillcraft.SkillCraft;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Server → client: one of your key actives (Detonate, Hurl…) has {@code ticksLeft} of its cooldown
 * left, out of {@code totalTicks}. Sent when it's used and when you join.
 *
 * @param active {@code KeyActiveInfo.key()}, such as "mining:detonate"
 */
public record ActiveCooldownPayload(String active, int ticksLeft, int totalTicks) implements CustomPacketPayload {

    public static final Type<ActiveCooldownPayload> TYPE = new Type<>(SkillCraft.id("active_cooldown"));
    public static final StreamCodec<ByteBuf, ActiveCooldownPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, ActiveCooldownPayload::active,
            ByteBufCodecs.VAR_INT, ActiveCooldownPayload::ticksLeft,
            ByteBufCodecs.VAR_INT, ActiveCooldownPayload::totalTicks,
            ActiveCooldownPayload::new);

    @Override
    public Type<ActiveCooldownPayload> type() {
        return TYPE;
    }
}
