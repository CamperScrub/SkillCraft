package com.camperscrub.skillcraft.skill.woodcutting;

import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.tree.TreeService;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.Optional;

/**
 * Woodcutting's Replanter node, which the player can switch off and on: when a player brings a whole tree down, a free sapling of the same
 * wood is planted where its lowest log stood, if it can grow there. Giant trees (dark oak, 2×2
 * spruce and jungle) get one sapling, so they come back as a normal-sized tree unless the player
 * plants three more.
 *
 * <p>The sapling is found by name, so modded trees named the usual way work too: {@code
 * mymod:maple_log} → {@code mymod:maple_sapling}.
 */
public final class Replanter implements TreeFelledListener {

    private final TreeService trees;

    public Replanter(TreeService trees) {
        this.trees = trees;
    }

    @Override
    public void onFelled(ServerPlayer player, ServerLevel level, FelledTree tree) {
        if (!trees.isOn(player, Skill.WOODCUTTING, WoodcuttingNodes.REPLANTER)) {
            return;
        }
        BlockPos at = tree.base();
        if (!level.getBlockState(at).isAir()) {
            return;
        }
        saplingFor(tree.baseBlock())
                .map(Block::defaultBlockState)
                .filter(sapling -> sapling.canSurvive(level, at))
                .ifPresent(sapling -> plant(level, at, sapling));
    }

    private static void plant(ServerLevel level, BlockPos at, BlockState sapling) {
        level.setBlockAndUpdate(at, sapling);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5,
                8, 0.3, 0.3, 0.3, 0);
        level.playSound(null, at, SoundEvents.CHERRY_SAPLING_PLACE, SoundSource.BLOCKS, 1.0f, 1.0f);
    }

    private static Optional<Block> saplingFor(Block log) {
        Identifier id = BuiltInRegistries.BLOCK.getKey(log);
        for (String path : saplingPaths(id.getPath())) {
            Optional<Block> sapling = BuiltInRegistries.BLOCK.getOptional(
                    Identifier.fromNamespaceAndPath(id.getNamespace(), path));
            if (sapling.isPresent()) {
                return sapling;
            }
        }
        return Optional.empty();
    }

    /**
     * The block names a log's sapling could have, best guess first: {@code stripped_oak_wood} →
     * oak_sapling, oak_propagule, oak_fungus. Empty if the name isn't a log's. Pure logic.
     */
    public static List<String> saplingPaths(String logPath) {
        String base = logPath.startsWith("stripped_") ? logPath.substring("stripped_".length()) : logPath;
        for (String suffix : List.of("_log", "_wood", "_stem", "_hyphae")) {
            if (base.endsWith(suffix) && base.length() > suffix.length()) {
                String wood = base.substring(0, base.length() - suffix.length());
                return List.of(wood + "_sapling", wood + "_propagule", wood + "_fungus");
            }
        }
        return List.of();
    }
}
