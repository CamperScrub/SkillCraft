package com.camperscrub.skillcraft.skill.excavation;

import com.camperscrub.skillcraft.data.PlacedBlockTracker;
import com.camperscrub.skillcraft.proc.ChanceSource;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.xp.SkillLevels;
import com.camperscrub.skillcraft.xp.XpService;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;

/**
 * Excavation's level 0 passive. Every natural block dug with a shovel rolls once for treasure
 * from its kind of ground. A find drops one item from that ground's table for the tier, gives
 * that tier's Excavation XP, and drops vanilla XP orbs.
 */
public final class TreasureHunterHandler {

    private final List<TreasureGround> grounds;
    private final List<TreasureFindSource> treasureFind;
    private final SkillLevels levels;
    private final XpService xp;
    private final PlacedBlockTracker placedBlocks;
    private final ChanceSource random;

    public TreasureHunterHandler(List<TreasureGround> grounds, List<TreasureFindSource> treasureFind, SkillLevels levels,
                                 XpService xp, PlacedBlockTracker placedBlocks, ChanceSource random) {
        this.grounds = List.copyOf(grounds);
        this.treasureFind = List.copyOf(treasureFind);
        this.levels = levels;
        this.xp = xp;
        this.placedBlocks = placedBlocks;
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
                .ifPresent(tier -> drop(serverLevel, serverPlayer, pos, ground.get(), tier));
    }

    /** Drops one {@code tier} item from {@code ground}'s table at {@code pos}, with its XP and orbs. */
    public void drop(ServerLevel level, ServerPlayer player, BlockPos pos, TreasureGround ground, TreasureTier tier) {
        LootTable table = level.getServer().reloadableRegistries().getLootTable(ground.lootTable(tier));
        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                .withOptionalParameter(LootContextParams.THIS_ENTITY, player)
                .create(LootContextParamSets.CHEST);
        table.getRandomItems(params, stack -> Block.popResource(level, pos, stack));

        xp.award(player, Skill.EXCAVATION, tier.excavationXp());
        int orbs = level.getRandom().nextIntBetweenInclusive(tier.minOrbXp(), tier.maxOrbXp());
        ExperienceOrb.award(level, Vec3.atCenterOf(pos), orbs);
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