package com.camperscrub.skillcraft.skill.mining;

import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.perk.BlockXpBoost;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.tree.TreeService;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Mining's Spelunker node: ores drop +20% vanilla experience per rank (+60% at max), anywhere,
 * including ores broken by Vein Miner, Tunnel Bore and Detonate.
 */
public final class Spelunker implements BlockXpBoost {

    public static double bonusPerRank() {
        return Config.get().mining.spelunkerXpPerRank;
    }

    private final TreeService trees;

    public Spelunker(TreeService trees) {
        this.trees = trees;
    }

    @Override
    public double multiplier(ServerPlayer player, BlockState state) {
        if (!state.is(ConventionalBlockTags.ORES)) {
            return 1;
        }
        return 1 + bonusPerRank() * trees.rank(player, Skill.MINING, MiningNodes.SPELUNKER);
    }
}
