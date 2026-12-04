package com.camperscrub.skillcraft.skill.herbalism;

import com.camperscrub.skillcraft.yield.YieldSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A Yield source that only applies once there's something to harvest: a ripe crop, or any natural
 * plant. An unripe crop drops its seed (or one carrot) and gets no bonus.
 */
public final class GatedYield implements YieldSource {

    private final YieldSource inner;

    public GatedYield(YieldSource inner) {
        this.inner = inner;
    }

    @Override
    public double yieldFor(ServerPlayer player, BlockState state) {
        return Crops.isHarvestable(state) ? inner.yieldFor(player, state) : 0;
    }
}
