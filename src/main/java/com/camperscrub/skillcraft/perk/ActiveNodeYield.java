package com.camperscrub.skillcraft.perk;

import java.util.function.DoubleSupplier;
import com.camperscrub.skillcraft.ability.AbilityService;
import com.camperscrub.skillcraft.ability.SuperAbility;
import com.camperscrub.skillcraft.tree.TreeService;
import com.camperscrub.skillcraft.yield.YieldSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A tree node that adds Yield per rank only while a super ability runs: Excavation's Power Dig. A
 * {@link NodeYield} that's switched off while the ability isn't active.
 */
public final class ActiveNodeYield implements YieldSource {

    private final AbilityService abilities;
    private final SuperAbility ability;
    private final NodeYield yield;

    /** @param node a node in {@code ability}'s skill tree */
    public ActiveNodeYield(AbilityService abilities, SuperAbility ability, TreeService trees, String node,
                           DoubleSupplier yieldPerRank, TagKey<Block> blocks) {
        this.abilities = abilities;
        this.ability = ability;
        this.yield = new NodeYield(trees, ability.skill(), node, yieldPerRank, blocks);
    }

    @Override
    public double yieldFor(ServerPlayer player, BlockState state) {
        return abilities.isActive(player, ability) ? yield.yieldFor(player, state) : 0;
    }
}
