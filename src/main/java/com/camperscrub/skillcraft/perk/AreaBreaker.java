package com.camperscrub.skillcraft.perk;

import com.camperscrub.skillcraft.ability.AbilityService;
import com.camperscrub.skillcraft.ability.SuperAbility;
import com.camperscrub.skillcraft.data.PlacedBlockTracker;
import com.camperscrub.skillcraft.skill.NodeRef;
import com.camperscrub.skillcraft.tree.TreeService;
import com.camperscrub.skillcraft.world.BlockShapes;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A level 750 capstone that widens a super ability: while it's active, breaking a block also
 * breaks the 8 around it, in a 3×3 square facing the way the player is looking. Only blocks in
 * {@code blocks} break (never one with contents or one a player placed), and only while holding
 * one of {@code tools}. Every block goes through the shared {@link ChainBreaker}, so XP, Yield and
 * durability apply to each. Mining's Tunnel Bore and Excavation's Wide Dig.
 */
public final class AreaBreaker {

    private final AbilityService abilities;
    private final SuperAbility ability;
    private final TreeService trees;
    private final NodeRef capstone;
    private final TagKey<Item> tools;
    private final TagKey<Block> blocks;
    private final ChainBreaker chain;
    private final PlacedBlockTracker placedBlocks;

    /** @param capstone the capstone in {@code ability}'s skill tree that turns it on */
    public AreaBreaker(AbilityService abilities, SuperAbility ability, TreeService trees, NodeRef capstone,
                       TagKey<Item> tools, TagKey<Block> blocks, ChainBreaker chain, PlacedBlockTracker placedBlocks) {
        this.abilities = abilities;
        this.ability = ability;
        this.trees = trees;
        this.capstone = capstone.requireIn(ability.skill());
        this.tools = tools;
        this.blocks = blocks;
        this.chain = chain;
        this.placedBlocks = placedBlocks;
    }

    public void register() {
        PlayerBlockBreakEvents.AFTER.register(this::onBlockBroken);
    }

    private void onBlockBroken(Level level, Player player, BlockPos pos, BlockState state, BlockEntity blockEntity) {
        if (chain.isBreaking() || !(player instanceof ServerPlayer serverPlayer)
                || !state.is(blocks) || !serverPlayer.getMainHandItem().is(tools)
                || !abilities.isActive(serverPlayer, ability)
                || !trees.hasCapstone(serverPlayer, capstone)) {
            return;
        }
        Direction facing = Direction.orderedByNearest(serverPlayer)[0];
        chain.breakAll(serverPlayer,
                ChainBreaker.breakable(level, BlockShapes.around(pos, facing.getAxis()), blocks, placedBlocks),
                held -> held.is(tools));
    }
}
