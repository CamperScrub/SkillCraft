package com.camperscrub.skillcraft.skill.herbalism;

import com.camperscrub.skillcraft.SkillCraft;
import com.camperscrub.skillcraft.tree.TreeService;
import com.camperscrub.skillcraft.util.Players;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Wide Till: tilling with a hoe also tills the dirt and grass around the block you click, 1 block
 * per rank (3×3 up to 7×7), for one durability in all. The hoe works on the other blocks exactly
 * as vanilla's does, so any block it can till is covered; the clicked block is left to vanilla.
 */
public final class WideTill {

    private static final TagKey<Block> TURNS_INTO_FARMLAND = TagKey.create(Registries.BLOCK,
            net.minecraft.resources.Identifier.withDefaultNamespace("turns_into_farmland"));

    private final TreeService trees;

    public WideTill(TreeService trees) {
        this.trees = trees;
    }

    public void register() {
        UseBlockCallback.EVENT.register(this::onUse);
    }

    private InteractionResult onUse(Player player, Level level, InteractionHand hand, BlockHitResult hit) {
        ItemStack hoe = player.getItemInHand(hand);
        if (level.isClientSide() || !(player instanceof ServerPlayer serverPlayer) || Players.isFake(serverPlayer)
                || !hoe.is(ItemTags.HOES) || hit.getDirection() != Direction.UP) {
            return InteractionResult.PASS;
        }
        int radius = HerbalismNodes.wideTillRadius(trees.rank(serverPlayer, HerbalismNodes.WIDE_TILL));
        BlockPos centre = hit.getBlockPos();
        if (radius <= 0 || !canTill(level, centre) || hoe.getMaxDamage() - hoe.getDamageValue() <= 2) {
            return InteractionResult.PASS;
        }
        int damage = hoe.getDamageValue();
        try {
            for (BlockPos pos : BlockPos.betweenClosed(centre.offset(-radius, 0, -radius), centre.offset(radius, 0, radius))) {
                if (!pos.equals(centre) && canTill(level, pos)) {
                    BlockHitResult top = new BlockHitResult(Vec3.atCenterOf(pos).add(0, 0.5, 0), Direction.UP,
                            pos.immutable(), false);
                    hoe.useOn(new UseOnContext(level, player, hand, hoe, top));
                }
            }
        } catch (RuntimeException e) {
            SkillCraft.LOGGER.warn("Wide Till failed", e);
        } finally {
            hoe.setDamageValue(damage); // one durability for the lot: vanilla charges the clicked block
        }
        return InteractionResult.PASS;
    }

    private static boolean canTill(Level level, BlockPos pos) {
        return level.getBlockState(pos).is(TURNS_INTO_FARMLAND) && level.getBlockState(pos.above()).isAir();
    }
}
