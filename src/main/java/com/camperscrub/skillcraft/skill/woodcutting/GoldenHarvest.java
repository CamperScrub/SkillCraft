package com.camperscrub.skillcraft.skill.woodcutting;

import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.proc.ProcKey;
import com.camperscrub.skillcraft.proc.ProcRoller;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.tree.TreeService;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

/**
 * Woodcutting's Golden Harvest node: each whole tree a player brings down has a 5% chance per rank
 * to drop an apple and a 0.5% chance per rank to drop a golden apple, from its top. Rolled with
 * the pseudo-random counter, so streaks stay fair.
 */
public final class GoldenHarvest implements TreeFelledListener {

    public static double appleChancePerRank() {
        return Config.get().woodcutting.goldenHarvestAppleChancePerRank;
    }

    public static double goldenAppleChancePerRank() {
        return Config.get().woodcutting.goldenHarvestGoldenAppleChancePerRank;
    }

    private static final ProcKey APPLE = new ProcKey("golden_harvest", "apple");
    private static final ProcKey GOLDEN_APPLE = new ProcKey("golden_harvest", "golden_apple");

    private final TreeService trees;
    private final ProcRoller procs;

    public GoldenHarvest(TreeService trees, ProcRoller procs) {
        this.trees = trees;
        this.procs = procs;
    }

    @Override
    public void onFelled(ServerPlayer player, ServerLevel level, FelledTree tree) {
        int rank = trees.rank(player, Skill.WOODCUTTING, WoodcuttingNodes.GOLDEN_HARVEST);
        if (rank == 0) {
            return;
        }
        if (procs.roll(player.getUUID(), APPLE, rank * appleChancePerRank())) {
            Block.popResource(level, tree.top(), new ItemStack(Items.APPLE));
        }
        if (procs.roll(player.getUUID(), GOLDEN_APPLE, rank * goldenAppleChancePerRank())) {
            Block.popResource(level, tree.top(), new ItemStack(Items.GOLDEN_APPLE));
            level.sendParticles(ParticleTypes.WAX_OFF, tree.top().getX() + 0.5, tree.top().getY() + 0.5,
                    tree.top().getZ() + 0.5, 12, 0.4, 0.4, 0.4, 0);
            level.playSound(null, tree.top(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0f, 1.2f);
        }
    }
}
