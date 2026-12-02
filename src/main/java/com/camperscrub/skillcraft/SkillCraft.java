package com.camperscrub.skillcraft;

import com.camperscrub.skillcraft.ability.*;
import com.camperscrub.skillcraft.command.SkillCraftCommand;
import com.camperscrub.skillcraft.data.*;
import com.camperscrub.skillcraft.event.*;
import com.camperscrub.skillcraft.feedback.AbilityEffects;
import com.camperscrub.skillcraft.feedback.CapstoneMessages;
import com.camperscrub.skillcraft.feedback.LevelUpFeedback;
import com.camperscrub.skillcraft.feedback.MilestoneFireworks;
import com.camperscrub.skillcraft.feedback.PassiveMessages;
import com.camperscrub.skillcraft.feedback.QueuedActionBar;
import com.camperscrub.skillcraft.network.AbilityStatusSender;
import com.camperscrub.skillcraft.network.OreSensePayload;
import com.camperscrub.skillcraft.particle.SkillCraftParticles;
import com.camperscrub.skillcraft.proc.ChanceSource;
import com.camperscrub.skillcraft.proc.ProcRoller;
import com.camperscrub.skillcraft.proc.PseudoRandomProcRoller;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.skill.SteppedPassives;
import com.camperscrub.skillcraft.skill.excavation.*;
import com.camperscrub.skillcraft.skill.mining.*;
import com.camperscrub.skillcraft.skill.swordsmanship.RuptureHandler;
import com.camperscrub.skillcraft.skill.swordsmanship.StabHandler;
import com.camperscrub.skillcraft.skill.swordsmanship.SwordsmanshipXp;
import com.camperscrub.skillcraft.skill.woodcutting.*;
import com.camperscrub.skillcraft.tree.SkillPointRules;
import com.camperscrub.skillcraft.tree.TreeRules;
import com.camperscrub.skillcraft.tree.TreeService;
import com.camperscrub.skillcraft.xp.*;
import com.camperscrub.skillcraft.yield.LevelYield;
import com.camperscrub.skillcraft.yield.YieldDropHandler;
import com.camperscrub.skillcraft.yield.YieldRoller;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class SkillCraft implements ModInitializer {
    public static final String MOD_ID = "skillcraft";

    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        SkillAttachments.init();
        SkillCraftParticles.register();

        XpCurve curve = new LinearTailXpCurve(LinearTailSettings.DEFAULTS);
        SkillPointRules pointRules = new SkillPointRules();
        MilestoneFireworks fireworks = new MilestoneFireworks(curve.maxLevel());
        fireworks.register();
        QueuedActionBar actionBar = new QueuedActionBar();
        actionBar.register();
        LevelUpFeedback levelUpFeedback = new LevelUpFeedback(pointRules, fireworks, curve.maxLevel(), true);
        SuperBreaker superBreaker = SuperAbilities.SUPER_BREAKER;
        LumberFrenzy lumberFrenzy = SuperAbilities.LUMBER_FRENZY;
        GigaDrillBreaker gigaDrillBreaker = SuperAbilities.GIGA_DRILL_BREAKER;
        List<SuperAbility> superAbilities = SuperAbilities.ALL;
        XpService xpService = new XpService(new XpRules(curve), List.of(
                levelUpFeedback, new PassiveMessages(SteppedPassives.all(), actionBar),
                new AbilityMessages(superAbilities, actionBar), new CapstoneMessages(actionBar)));
        SkillLevels levels = (player, skill) -> curve.levelForXp(xpService.skillsOf(player).xp(skill));
        AbilityService abilities = new AbilityService(superAbilities, levels, new AbilityStatusSender(), new AbilityEffects());
        new AbilityEventHandler(abilities).register();
        TreeService trees = new TreeService(new TreeRules(pointRules), levels);
        new TreeEventHandler(trees, actionBar).register();
        BreakSpeedBoosts.register((player, state) ->
                player instanceof ServerPlayer serverPlayer ? abilities.breakSpeedMultiplier(serverPlayer, state) : 1);

        PlacedBlockTracker placedBlocks = new ChunkPlacedBlockTracker();
        BlockPlacedCallback.EVENT.register(placedBlocks::markPlaced);
        new PlacedBlockCleanup(placedBlocks).register();
        new SweepHandler(levels, placedBlocks).register();
        new TreasureHunterHandler(List.of(
                TreasureGround.of("farmland"), TreasureGround.of("forest_floor"), TreasureGround.of("desert"),
                TreasureGround.of("riverbed"), TreasureGround.of("clay"), TreasureGround.of("swamp"),
                TreasureGround.of("nether")
        ), List.of(player -> abilities.isActive(player, gigaDrillBreaker) ? GigaDrillBreaker.TREASURE_FIND : 0),
                levels, xpService, placedBlocks, new TreasureFeedback(actionBar),
                ChanceSource.of(RandomSource.create())).register();
        new PlacedBlockPistonHandler(placedBlocks).register();
        new OreSense(abilities, superBreaker, placedBlocks,
                (player, ores) -> ServerPlayNetworking.send(player, new OreSensePayload(ores))).register();
        new BlockBreakXpHandler(xpService, placedBlocks, List.of(
                MiningXp.table(),
                WoodcuttingXp.table(),
                ExcavationXp.table()
        )).register();

        SpawnOriginTracker spawnOrigins = new AttachmentSpawnOriginTracker();
        MobSpawnedCallback.EVENT.register(spawnOrigins::record);
        new CombatXpHandler(xpService, new CombatXpRules(0.5), SwordsmanshipXp.mobTable(), spawnOrigins).register();

        // Passives
        ProcRoller procs = new PseudoRandomProcRoller(ChanceSource.of(RandomSource.create()));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> procs.forget(handler.getPlayer().getUUID()));

        new YieldDropHandler(List.of(
                new LevelYield(Skill.MINING, MiningTags.MINING_YIELD, levels),        // Bountiful Veins
                new LevelYield(Skill.WOODCUTTING, WoodcuttingTags.WOODCUTTING_YIELD, levels), // Timber Yield
                new AbilityYield(superBreaker, MiningTags.MINING_YIELD, abilities, levels),
                new AbilityYield(lumberFrenzy, WoodcuttingTags.WOODCUTTING_YIELD, abilities, levels),
                new AbilityYield(gigaDrillBreaker, ExcavationTags.EXCAVATION_YIELD, abilities, levels)
        ), new YieldRoller(procs), placedBlocks).register();
        new LumberFrenzyOrbs(abilities, lumberFrenzy, placedBlocks, procs).register();

        new LuckyStrikeDropHandler(List.of(
                LuckyStrikeList.of("stone"),
                LuckyStrikeList.of("deepslate"),
                LuckyStrikeList.of("netherrack")
        ), levels, procs, placedBlocks).register();

        new RuptureHandler(levels, procs, abilities, SuperAbilities.SERRATED_STRIKES).register();
        new StabHandler(levels).register();

        new SkillCraftCommand(xpService, curve, trees).register();
    }
}