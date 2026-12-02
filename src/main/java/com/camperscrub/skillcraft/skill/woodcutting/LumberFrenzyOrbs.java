package com.camperscrub.skillcraft.skill.woodcutting;

import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.ability.AbilityService;
import com.camperscrub.skillcraft.ability.SuperAbility;
import com.camperscrub.skillcraft.data.PlacedBlockTracker;
import com.camperscrub.skillcraft.proc.ProcKey;
import com.camperscrub.skillcraft.proc.ProcRoller;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * While Lumber Frenzy is active, every natural log broken (including each swept log) has its own
 * 15% chance to drop 3-5 vanilla XP, so Mending can repair the axe. About 0.6 XP per log on average.
 */
public final class LumberFrenzyOrbs {

    private static double chance() {
        return Config.get().abilities.lumberFrenzyOrbChance;
    }

    private static final int MIN_XP = 3;
    private static final int MAX_XP = 5;
    private static final ProcKey KEY = ProcKey.of("lumber_frenzy_orbs");

    private final AbilityService abilities;
    private final SuperAbility lumberFrenzy;
    private final PlacedBlockTracker placedBlocks;
    private final ProcRoller procs;

    public LumberFrenzyOrbs(AbilityService abilities, SuperAbility lumberFrenzy, PlacedBlockTracker placedBlocks,
                            ProcRoller procs) {
        this.abilities = abilities;
        this.lumberFrenzy = lumberFrenzy;
        this.placedBlocks = placedBlocks;
        this.procs = procs;
    }

    public void register() {
        // Swept logs are broken through the player's game mode, so they fire this event too.
        PlayerBlockBreakEvents.AFTER.register(this::onBlockBroken);
    }

    private void onBlockBroken(Level level, Player player, BlockPos pos, BlockState state, BlockEntity blockEntity) {
        if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer serverPlayer)
                || !state.is(WoodcuttingTags.WOODCUTTING_YIELD)
                || placedBlocks.isPlaced(level, pos)
                || !abilities.isActive(serverPlayer, lumberFrenzy)) {
            return;
        }
        if (procs.roll(player.getUUID(), KEY, chance())) {
            int xp = serverLevel.getRandom().nextIntBetweenInclusive(MIN_XP, MAX_XP);
            ExperienceOrb.award(serverLevel, Vec3.atCenterOf(pos), xp);
        }
    }
}