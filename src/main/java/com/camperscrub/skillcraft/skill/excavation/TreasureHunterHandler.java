package com.camperscrub.skillcraft.skill.excavation;

import com.camperscrub.skillcraft.data.PlacedBlockTracker;
import com.camperscrub.skillcraft.proc.ChanceSource;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.xp.SkillLevels;
import com.camperscrub.skillcraft.xp.XpService;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Excavation's level 0 passive. Every natural block dug with a shovel rolls once for treasure
 * from its kind of ground. A find drops one item from that ground's table for the tier, gives
 * that tier's Excavation XP, and drops vanilla XP orbs. From level 400, Refined Finds can add a
 * second item, possibly one tier higher.
 *
 * <p>Tree nodes plug in through the constructor: Treasure Find sources (Treasure Sense), second
 * find modifiers (Keen Eye, Buried Riches) and table swaps (Gold Digger, Fossil Hunter).
 */
public final class TreasureHunterHandler {

    private final List<TreasureGround> grounds;
    private final List<TreasureFindSource> treasureFind;
    private final SkillLevels levels;
    private final XpService xp;
    private final PlacedBlockTracker placedBlocks;
    private final TreasureFeedback feedback;
    private final ChanceSource random;
    private final List<SecondFindModifier> secondFindModifiers;
    private final List<TreasureTableSwap> tableSwaps;

    public TreasureHunterHandler(List<TreasureGround> grounds, List<TreasureFindSource> treasureFind,
                                 List<SecondFindModifier> secondFindModifiers, List<TreasureTableSwap> tableSwaps,
                                 SkillLevels levels, XpService xp, PlacedBlockTracker placedBlocks,
                                 TreasureFeedback feedback, ChanceSource random) {
        this.grounds = List.copyOf(grounds);
        this.treasureFind = List.copyOf(treasureFind);
        this.secondFindModifiers = List.copyOf(secondFindModifiers);
        this.tableSwaps = List.copyOf(tableSwaps);
        this.levels = levels;
        this.xp = xp;
        this.placedBlocks = placedBlocks;
        this.feedback = feedback;
        this.random = random;
    }

    public void register() {
        PlayerBlockBreakEvents.AFTER.register(this::onBlockBroken);
    }

    private void onBlockBroken(Level level, Player player, BlockPos pos, BlockState state, BlockEntity blockEntity) {
        if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer serverPlayer)
                || player.isCreative()
                || !player.getMainHandItem().is(ItemTags.SHOVELS)
                // The mark is still there: PlacedBlockCleanup forgets it at the end of the tick.
                || placedBlocks.isPlaced(level, pos)) {
            return;
        }
        Optional<TreasureGround> ground = groundOf(state);
        if (ground.isEmpty()) {
            return;
        }
        int excavation = levels.level(player, Skill.EXCAVATION);
        double find = 0;
        for (TreasureFindSource source : treasureFind) {
            find += source.treasureFindFor(serverPlayer);
        }
        TreasureRoll.roll(excavation, find, random)
                .ifPresent(tier -> find(serverLevel, serverPlayer, pos, ground.get(), tier, excavation));
    }

    /** The first find, then Refined Finds' second item. A second find never triggers another. */
    private void find(ServerLevel level, ServerPlayer player, BlockPos pos, TreasureGround ground,
                      TreasureTier tier, int excavation) {
        feedback.found(level, player, pos, tier, drop(level, player, pos, ground, tier));
        double secondChance = RefinedFinds.secondFindChance(excavation);
        for (SecondFindModifier modifier : secondFindModifiers) {
            secondChance = modifier.modify(player, secondChance);
        }
        secondChance = Math.min(secondChance, 1);
        RefinedFinds.secondFind(tier, secondChance, RefinedFinds.upgradeChance(excavation), random).ifPresent(second -> {
            List<ItemStack> items = drop(level, player, pos, ground, second);
            if (second == TreasureTier.MYTHIC) {
                feedback.mythic(level, player, pos, items);
            } else if (second != tier) {
                feedback.refined(level, player, pos, tier, second);
            } else {
                feedback.found(level, player, pos, second, items);
            }
        });
    }

    /**
     * Drops one {@code tier} item from {@code ground}'s table at {@code pos}, with its XP and orbs.
     * Mythic items glow. Returns what was dropped.
     */
    public List<ItemStack> drop(ServerLevel level, ServerPlayer player, BlockPos pos, TreasureGround ground,
                                TreasureTier tier) {
        ResourceKey<LootTable> tableKey = ground.lootTable(tier);
        for (TreasureTableSwap swap : tableSwaps) {
            Optional<ResourceKey<LootTable>> swapped = swap.tableFor(player, tier, level.getRandom());
            if (swapped.isPresent()) {
                tableKey = swapped.get();
                break;
            }
        }
        LootTable table = level.getServer().reloadableRegistries().getLootTable(tableKey);
        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                .withOptionalParameter(LootContextParams.THIS_ENTITY, player)
                .create(LootContextParamSets.CHEST);
        List<ItemStack> items = new ArrayList<>();
        table.getRandomItems(params, items::add);
        for (ItemStack stack : items) {
            spawn(level, pos, stack, tier == TreasureTier.MYTHIC);
        }

        xp.award(player, Skill.EXCAVATION, tier.excavationXp());
        int orbs = level.getRandom().nextIntBetweenInclusive(tier.minOrbXp(), tier.maxOrbXp());
        ExperienceOrb.award(level, Vec3.atCenterOf(pos), orbs);
        return items;
    }

    /** Pops the item up out of the hole with a little sideways scatter. Mythic items glow. */
    private static void spawn(ServerLevel level, BlockPos pos, ItemStack stack, boolean glowing) {
        RandomSource random = level.getRandom();
        ItemEntity item = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5, stack,
                (random.nextDouble() - 0.5) * 0.1, 0.3, (random.nextDouble() - 0.5) * 0.1);
        item.setDefaultPickUpDelay();
        item.setGlowingTag(glowing);
        level.addFreshEntity(item);
    }

    private Optional<TreasureGround> groundOf(BlockState state) {
        for (TreasureGround ground : grounds) {
            if (state.is(ground.blocks())) {
                return Optional.of(ground);
            }
        }
        return Optional.empty();
    }
}