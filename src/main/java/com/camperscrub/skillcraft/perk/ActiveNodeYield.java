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

/** A tree node that adds Yield per rank only while a super ability runs: Excavation's Power Dig. */
public final class ActiveNodeYield implements YieldSource {

    private final AbilityService abilities;
    private final SuperAbility ability;
    private final TreeService trees;
    private final String node;
    private final DoubleSupplier yieldPerRank;
    private final TagKey<Block> blocks;

    public ActiveNodeYield(AbilityService abilities, SuperAbility ability, TreeService trees, String node,
                           DoubleSupplier yieldPerRank, TagKey<Block> blocks) {
        this.abilities = abilities;
        this.ability = ability;
        this.trees = trees;
        this.node = node;
        this.yieldPerRank = yieldPerRank;
        this.blocks = blocks;
    }

    @Override
    public double yieldFor(ServerPlayer player, BlockState state) {
        if (!state.is(blocks) || !abilities.isActive(player, ability)) {
            return 0;
        }
        return trees.rank(player, ability.skill(), node) * yieldPerRank.getAsDouble();
    }
}
