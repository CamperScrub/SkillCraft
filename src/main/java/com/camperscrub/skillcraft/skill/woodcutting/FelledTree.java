package com.camperscrub.skillcraft.skill.woodcutting;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;

/**
 * A natural tree a player just brought down completely, by hand or with Sweep.
 *
 * @param base      where its lowest log was
 * @param baseBlock what its lowest log was (oak log, crimson stem and so on), for Replanter
 * @param top       where its highest log was, where Golden Harvest's apples fall from
 */
public record FelledTree(BlockPos base, Block baseBlock, BlockPos top) {
}
