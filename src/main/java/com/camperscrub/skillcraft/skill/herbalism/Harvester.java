package com.camperscrub.skillcraft.skill.herbalism;

import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.xp.SkillLevels;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.List;
import java.util.function.Function;

/**
 * Harvests one plant for a player without breaking it the usual way: Reap's right-click, berry
 * picking, and Green Fingers. It rolls the plant's own loot table (so Yield, Fortune and every
 * other drop perk apply), leaves the plant as it should be (replanted, or a bush with fewer
 * berries), and fires the normal block break events before and after, so claim mods can say no
 * and XP is awarded like any other break. Server thread only.
 */
public final class Harvester {

    private final SkillLevels levels;
    private boolean harvesting;
    private Item reapSeed;

    public Harvester(SkillLevels levels) {
        this.levels = levels;
    }

    /** True while a harvest is running, so the break events it fires don't start more. */
    public boolean isHarvesting() {
        return harvesting;
    }

    /** The item Reap will replant from the drops being rolled, or null. The drop perks leave one of it alone. */
    public Item reapSeed() {
        return reapSeed;
    }

    /**
     * Harvests the ripe crop, berry bush or glow berry vine at {@code pos}. A crop replants itself
     * from its own drops (Regrowth may bring it back part-grown), sweet berries go back to one
     * stage and glow berries to none.
     *
     * @return false if there was nothing to harvest or something (a claim) said no
     */
    public boolean harvest(ServerPlayer player, ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.is(Blocks.SWEET_BERRY_BUSH) && Crops.isRipeCrop(state)) {
            return take(player, level, pos, state, null, drops -> Crops.withAge(state, 1));
        }
        if (state.hasProperty(BlockStateProperties.BERRIES) && Crops.isHarvestable(state)) {
            return take(player, level, pos, state, null,
                    drops -> state.setValue(BlockStateProperties.BERRIES, false));
        }
        if (Crops.isRipeCrop(state)) {
            Item seed = state.getCloneItemStack(level, pos, false).getItem();
            return take(player, level, pos, state, seed, drops -> replanted(player, level, pos, state, seed, drops));
        }
        return false;
    }

    /** Takes a plant that doesn't regrow in place (the top of a cane, a melon off its stem): the block goes. */
    public boolean pick(ServerPlayer player, ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return take(player, level, pos, state, null, drops -> level.getFluidState(pos).createLegacyBlock());
    }

    private boolean take(ServerPlayer player, ServerLevel level, BlockPos pos, BlockState state, Item seed,
                         Function<List<ItemStack>, BlockState> after) {
        if (harvesting || !level.mayInteract(player, pos)
                || !PlayerBlockBreakEvents.BEFORE.invoker().beforeBlockBreak(level, player, pos, state, null)) {
            return false;
        }
        harvesting = true;
        reapSeed = seed;
        try {
            List<ItemStack> drops = Block.getDrops(state, level, pos, null, player, player.getMainHandItem());
            BlockState result = after.apply(drops);
            level.levelEvent(2001, pos, Block.getId(state));
            level.setBlock(pos, result, Block.UPDATE_ALL);
            for (ItemStack drop : drops) {
                if (!drop.isEmpty()) {
                    Block.popResource(level, pos, drop);
                }
            }
            reapSeed = null;
            PlayerBlockBreakEvents.AFTER.invoker().afterBlockBreak(level, player, pos, state, null);
        } finally {
            reapSeed = null;
            harvesting = false;
        }
        return true;
    }

    /** The crop's new state: one seed taken out of the drops to plant, grown by Regrowth. Empty ground if it dropped none. */
    private BlockState replanted(ServerPlayer player, ServerLevel level, BlockPos pos, BlockState state, Item seed,
                                 List<ItemStack> drops) {
        for (ItemStack drop : drops) {
            if (drop.is(seed) && !drop.isEmpty()) {
                drop.shrink(1);
                double regrowth = Regrowth.atLevel(levels.level(player, Skill.HERBALISM));
                int stages = Regrowth.stages(regrowth, player.getRandom().nextDouble(), Crops.maxAge(state));
                return Crops.withAge(state, stages);
            }
        }
        return level.getFluidState(pos).createLegacyBlock();
    }
}
