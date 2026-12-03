package com.camperscrub.skillcraft.skill.excavation;

import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.network.DowsingPayload;
import com.camperscrub.skillcraft.perk.BlockHighlighter;
import com.camperscrub.skillcraft.world.BlockShapes;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.tree.TreeService;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BrushableBlock;

import java.util.List;

/**
 * Excavation's level 250 capstone: while the player holds a shovel, suspicious sand and suspicious
 * gravel (any brushable block, so modded ones too) within 16 blocks are outlined through walls,
 * like Ore Sense. The scanning and sending is a {@link BlockHighlighter}.
 */
public final class Dowsing {

    public static int radius() {
        return Config.get().excavation.dowsingRadius;
    }

    public static final int MAX_BLOCKS = 100;

    private final BlockHighlighter highlighter;

    public Dowsing(TreeService trees) {
        this.highlighter = new BlockHighlighter(
                player -> !player.isSpectator() && player.getMainHandItem().is(ItemTags.SHOVELS)
                        && trees.hasCapstone(player, Skill.EXCAVATION, ExcavationNodes.DOWSING),
                Dowsing::scan,
                (player, blocks) -> ServerPlayNetworking.send(player, new DowsingPayload(blocks)));
    }

    public void register() {
        // Registered in common code, so both sides know the payload.
        PayloadTypeRegistry.clientboundPlay().register(DowsingPayload.TYPE, DowsingPayload.CODEC);
        highlighter.register();
    }

    private static List<BlockPos> scan(ServerPlayer player) {
        Level level = player.level();
        return BlockShapes.sphereScan(player.blockPosition(), radius(),
                pos -> level.getBlockState(pos).getBlock() instanceof BrushableBlock, MAX_BLOCKS);
    }
}
