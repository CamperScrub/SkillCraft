package com.camperscrub.skillcraft.skill.herbalism;

import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.xp.BlockXpTable;
import net.minecraft.world.level.block.Blocks;

/**
 * Herbalism XP (design doc, "XP"): ripe crops and natural plants. Crops only count when ripe;
 * stacked plants and fruit blocks count for the parts that grew; a placed plant gives nothing
 * (crops are the exception, see {@link Crops#ignoresPlacedRule}).
 */
public final class HerbalismXp {

    private HerbalismXp() {
    }

    public static BlockXpTable table() {
        return BlockXpTable.builder(Skill.HERBALISM)
                .block(Blocks.WITHER_ROSE, 500)
                .block(Blocks.ALLIUM, 300)
                .blocks(150, Blocks.RED_TULIP, Blocks.ORANGE_TULIP, Blocks.WHITE_TULIP, Blocks.PINK_TULIP,
                        Blocks.BLUE_ORCHID, Blocks.AZURE_BLUET, Blocks.OXEYE_DAISY, Blocks.CORNFLOWER,
                        Blocks.LILY_OF_THE_VALLEY, Blocks.RED_MUSHROOM, Blocks.BROWN_MUSHROOM)
                .blocks(100, Blocks.DANDELION, Blocks.POPPY, Blocks.LILY_PAD, Blocks.TORCHFLOWER, Blocks.PITCHER_PLANT)
                .blocks(50, Blocks.CRIMSON_FUNGUS, Blocks.WARPED_FUNGUS, Blocks.CRIMSON_ROOTS, Blocks.WARPED_ROOTS,
                        Blocks.SUNFLOWER, Blocks.LILAC, Blocks.ROSE_BUSH, Blocks.PEONY)
                .blocks(30, Blocks.SUGAR_CANE, Blocks.CACTUS)
                .blocks(20, Blocks.MELON, Blocks.PUMPKIN)
                .blocks(10, Blocks.SHORT_GRASS, Blocks.TALL_GRASS, Blocks.FERN, Blocks.LARGE_FERN, Blocks.VINE,
                        Blocks.SEAGRASS, Blocks.TALL_SEAGRASS, Blocks.BAMBOO)
                .blocks(3, Blocks.KELP, Blocks.KELP_PLANT)
                // Ripe crops: cocoa is 30, the rest (including modded ones in the crops tag) 50.
                .when(state -> state.is(Blocks.COCOA) && Crops.isRipeCrop(state), 30)
                .when(Crops::isRipeCrop, 50)
                // Glow berries: any cave vine that has berries.
                .when(state -> state.is(Blocks.CAVE_VINES) || state.is(Blocks.CAVE_VINES_PLANT)
                        ? Crops.isHarvestable(state) : false, 3)
                .build();
    }

}
