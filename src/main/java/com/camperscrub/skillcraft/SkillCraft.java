package com.camperscrub.skillcraft;

import com.camperscrub.skillcraft.xp.ConfiguredXpCurve;
import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.config.ConfigSync;
import com.camperscrub.skillcraft.perk.KeyActive;
import com.camperscrub.skillcraft.data.SavedCooldowns;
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
import com.camperscrub.skillcraft.perk.*;
import com.camperscrub.skillcraft.proc.ChanceSource;
import com.camperscrub.skillcraft.proc.ProcRoller;
import com.camperscrub.skillcraft.proc.PseudoRandomProcRoller;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.skill.SteppedPassives;
import com.camperscrub.skillcraft.skill.excavation.*;
import com.camperscrub.skillcraft.skill.mining.*;
import com.camperscrub.skillcraft.skill.swordsmanship.*;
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
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Set;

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

        XpCurve curve = new ConfiguredXpCurve();
        SkillPointRules pointRules = new SkillPointRules();
        MilestoneFireworks fireworks = new MilestoneFireworks(curve.maxLevel());
        fireworks.register();
        QueuedActionBar actionBar = new QueuedActionBar();
        actionBar.register();
        LevelUpFeedback levelUpFeedback = new LevelUpFeedback(pointRules, fireworks, curve.maxLevel());
        SuperBreaker superBreaker = SuperAbilities.SUPER_BREAKER;
        LumberFrenzy lumberFrenzy = SuperAbilities.LUMBER_FRENZY;
        GigaDrillBreaker gigaDrillBreaker = SuperAbilities.GIGA_DRILL_BREAKER;
        List<SuperAbility> superAbilities = SuperAbilities.ALL;
        XpService xpService = new XpService(new XpRules(curve), List.of(
                levelUpFeedback, new PassiveMessages(SteppedPassives.all(), actionBar),
                new AbilityMessages(superAbilities, actionBar), new CapstoneMessages(actionBar)));
        SkillLevels levels = (player, skill) -> curve.levelForXp(xpService.skillsOf(player).xp(skill));
        TreeService trees = new TreeService(new TreeRules(pointRules), levels);
        new TreeEventHandler(trees, actionBar).register();
        AbilityService abilities = new AbilityService(superAbilities, levels, new AbilityStatusSender(),
                new AbilityEffects((player, ability) -> trees.hasCapstone(player, ability.skill(), TreeAbilityTuning.MASTERY)),
                new TreeAbilityTuning(trees));
        new AbilityEventHandler(abilities).register();
        BreakSpeedBoosts.register((player, state) ->
                player instanceof ServerPlayer serverPlayer ? abilities.breakSpeedMultiplier(serverPlayer, state) : 1);

        PlacedBlockTracker placedBlocks = new ChunkPlacedBlockTracker();
        ChainBreaker chain = new ChainBreaker();
        BlockPlacedCallback.EVENT.register(placedBlocks::markPlaced);
        new PlacedBlockCleanup(placedBlocks).register();
        new TreasureHunterHandler(List.of(
                TreasureGround.of("farmland"), TreasureGround.of("forest_floor"), TreasureGround.of("desert"),
                TreasureGround.of("riverbed"), TreasureGround.of("clay"), TreasureGround.of("swamp"),
                TreasureGround.of("nether")
        ), List.of(
                player -> abilities.isActive(player, gigaDrillBreaker) ? GigaDrillBreaker.treasureFind() : 0,
                player -> trees.rank(player, Skill.EXCAVATION, ExcavationNodes.TREASURE_SENSE)
                        * ExcavationNodes.treasureSenseFind()
        ), List.of(
                // Keen Eye adds, then Buried Riches doubles the total during Giga Drill Breaker.
                (player, chance) -> chance + trees.rank(player, Skill.EXCAVATION, ExcavationNodes.KEEN_EYE)
                        * ExcavationNodes.keenEyeSecondFind(),
                (player, chance) -> abilities.isActive(player, gigaDrillBreaker)
                        && trees.hasCapstone(player, Skill.EXCAVATION, ExcavationNodes.BURIED_RICHES)
                        ? chance * ExcavationNodes.buriedRichesMultiplier() : chance
        ), List.of(
                TreasureTableSwap.of(trees, ExcavationNodes.GOLD_DIGGER, Set.of(TreasureTier.COMMON, TreasureTier.UNCOMMON)),
                TreasureTableSwap.of(trees, ExcavationNodes.FOSSIL_HUNTER, Set.of(TreasureTier.COMMON))
        ), levels, xpService, placedBlocks, new TreasureFeedback(actionBar),
                ChanceSource.of(RandomSource.create())).register();
        new PlacedBlockPistonHandler(placedBlocks).register();
        new OreSense(abilities, superBreaker, placedBlocks,
                (player, ores) -> ServerPlayNetworking.send(player, new OreSensePayload(ores)),
                player -> trees.rank(player, Skill.MINING, MiningNodes.DEEP_SENSE) * MiningNodes.deepSenseBlocks()).register();
        new BlockBreakXpHandler(xpService, placedBlocks, List.of(
                MiningXp.table(),
                WoodcuttingXp.table(),
                ExcavationXp.table()
        )).register();

        SpawnOriginTracker spawnOrigins = new AttachmentSpawnOriginTracker();
        MobSpawnedCallback.EVENT.register(spawnOrigins::record);
        new CombatXpHandler(xpService, new CombatXpRules(() -> Config.get().xp.killBonusFactor), SwordsmanshipXp.mobTable(), spawnOrigins).register();

        // Passives
        ProcRoller procs = new PseudoRandomProcRoller(ChanceSource.of(RandomSource.create()));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> procs.forget(handler.getPlayer().getUUID()));

        SweepHandler sweep = new SweepHandler(levels, trees, chain, placedBlocks, List.of(
                new Replanter(trees), new GoldenHarvest(trees, procs)));
        sweep.register();

        new SmeltersTouch(trees, placedBlocks).register(); // before Yield, so Yield copies the ingots
        new Glassblower(trees, placedBlocks).register();   // before Yield, so Yield copies the glass
        new ClayCollector(trees, placedBlocks).register(); // before Yield, so Yield copies the extra balls
        new YieldDropHandler(List.of(
                new LevelYield(Skill.MINING, MiningTags.MINING_YIELD, levels),        // Bountiful Veins
                new NodeYield(trees, Skill.MINING, MiningNodes.RICH_VEINS, MiningNodes::richVeinsYield, MiningTags.MINING_YIELD),
                new NodeYield(trees, Skill.MINING, MiningNodes.GEM_SENSE, MiningNodes::gemSenseYield, MiningTags.GEM_ORES),
                new NodeYield(trees, Skill.MINING, MiningNodes.DEEPSLATE_RICHES, MiningNodes::deepslateRichesYield,
                        MiningTags.DEEPSLATE_ORES),
                new Jackpot(trees, procs, actionBar),
                new LevelYield(Skill.WOODCUTTING, WoodcuttingTags.WOODCUTTING_YIELD, levels), // Timber Yield
                new NodeYield(trees, Skill.WOODCUTTING, WoodcuttingNodes.BOUNTIFUL_LOGS,
                        WoodcuttingNodes::bountifulLogsYield, WoodcuttingTags.WOODCUTTING_YIELD),
                new Timber(trees, sweep),
                new AbilityYield(superBreaker, MiningTags.MINING_YIELD, abilities, levels),
                new AbilityYield(lumberFrenzy, WoodcuttingTags.WOODCUTTING_YIELD, abilities, levels),
                new AbilityYield(gigaDrillBreaker, ExcavationTags.EXCAVATION_YIELD, abilities, levels),
                new NodeYield(trees, Skill.EXCAVATION, ExcavationNodes.RICH_SOIL, ExcavationNodes::richSoilYield,
                        ExcavationTags.EXCAVATION_YIELD),
                new ActiveNodeYield(abilities, gigaDrillBreaker, trees, ExcavationNodes.POWER_DIG,
                        ExcavationNodes::powerDigYield, ExcavationTags.EXCAVATION_YIELD)
        ), new YieldRoller(procs), placedBlocks).register();
        new Sawmill(trees, placedBlocks).register(); // after Yield, so Yield's extra logs become planks
        new LumberFrenzyOrbs(abilities, lumberFrenzy, placedBlocks, procs).register();

        new LuckyStrikeDropHandler(List.of(
                LuckyStrikeList.of("stone"),
                LuckyStrikeList.of("deepslate"),
                LuckyStrikeList.of("netherrack")
        ), levels, procs, placedBlocks).register();

        // Mining tree (the Yield nodes, Jackpot and Smelter's Touch are with the drop handlers above)
        VeinMinerKeys veinMinerKeys = new VeinMinerKeys();
        veinMinerKeys.register();
        new VeinMiner(trees, veinMinerKeys, chain, placedBlocks).register();
        new TunnelBore(abilities, superBreaker, trees, chain, placedBlocks).register();
        Overdrive.create(abilities, superBreaker, trees, placedBlocks).register();
        new Magnetism(trees).register();
        new DeepDweller(abilities, superBreaker, trees).register();
        BlockXpBoosts.register(new Spelunker(trees));
        DurabilitySavers.register(new NodeDurabilitySaver(trees, Skill.MINING, MiningNodes.HARDENED_PICKS,
                MiningNodes::hardenedPicksSave, ItemTags.PICKAXES));
        // Common code, so the client works out the same mining speed as the server.
        BreakSpeedBoosts.register(new NodeSpeedBoost(trees, Skill.MINING, MiningNodes.SWIFT_STRIKES,
                MiningNodes::swiftStrikesSpeed, ItemTags.PICKAXES, BlockTags.MINEABLE_WITH_PICKAXE));

        // Woodcutting tree (Bountiful Logs, Timber! and Sawmill are with the drop handlers above,
        // Wider Sweep, Forest Walker, Replanter and Golden Harvest are part of Sweep)
        new LeafFall(trees, placedBlocks).register();
        new LeafBonus(trees, placedBlocks).register();
        new MushroomLogger(trees, chain, placedBlocks).register();
        new GreenThumb(trees).register();
        new AbilityExtender(abilities, lumberFrenzy, trees, WoodcuttingNodes.MOMENTUM, WoodcuttingTags.WOODCUTTING_YIELD,
                WoodcuttingNodes::momentumTicksPerLog, WoodcuttingNodes::momentumMaxTicks, placedBlocks).register();
        DurabilitySavers.register(new NodeDurabilitySaver(trees, Skill.WOODCUTTING, WoodcuttingNodes.HARDENED_AXES,
                WoodcuttingNodes::hardenedAxesSave, ItemTags.AXES));
        BreakSpeedBoosts.register(new NodeSpeedBoost(trees, Skill.WOODCUTTING, WoodcuttingNodes.SHARP_AXES,
                WoodcuttingNodes::sharpAxesSpeed, ItemTags.AXES, BlockTags.MINEABLE_WITH_AXE));


        // Excavation tree (Treasure Sense, Keen Eye, Buried Riches, Gold Digger and Fossil Hunter are
        // part of Treasure Hunter; Rich Soil, Power Dig, Glassblower and Clay Collector are with the
        // drop handlers above)
        new Dowsing(trees).register();
        new WideDig(abilities, gigaDrillBreaker, trees, chain, placedBlocks).register();
        new PathMaker(trees).register();
        Archaeologist.install(trees);
        new AbilityExtender(abilities, gigaDrillBreaker, trees, ExcavationNodes.MOMENTUM, ExcavationTags.EXCAVATION_YIELD,
                ExcavationNodes::momentumTicksPerBlock, ExcavationNodes::momentumMaxTicks, placedBlocks).register();
        DurabilitySavers.register(new NodeDurabilitySaver(trees, Skill.EXCAVATION, ExcavationNodes.HARDENED_SHOVELS,
                ExcavationNodes::hardenedShovelsSave, ItemTags.SHOVELS));

        // Swordsmanship passives and tree. The damage nodes go before Stab, so their percentages
        // don't multiply Stab's bonus.
        SuperAbility serratedStrikes = SuperAbilities.SERRATED_STRIKES;
        RuptureHandler rupture = new RuptureHandler(levels, procs, abilities, serratedStrikes, trees);
        rupture.register();
        new DuelistPerks(trees).register();
        new StabHandler(levels).register();
        CritPerks.install(trees);
        new SwiftBlade(trees).register();
        new Bloodrush(abilities, serratedStrikes, trees).register();
        DurabilitySavers.register(new NodeDurabilitySaver(trees, Skill.SWORDSMANSHIP, SwordsmanshipNodes.HARDENED_BLADES,
                SwordsmanshipNodes::hardenedBladesSave, ItemTags.SWORDS));

        List<KeyActive> keyActives = List.of(
                new Detonate(trees, chain, placedBlocks, actionBar),
                new Hurl(trees, sweep, placedBlocks, actionBar),
                new GroundPound(trees, chain, placedBlocks, actionBar),
                new Whirlwind(trees, rupture, actionBar));
        // Before KeyActiveService, so a rejoining player's cooldowns are back before they're sent.
        SavedCooldowns.register(abilities, keyActives);
        new KeyActiveService(keyActives).register();

        ConfigSync.register();
        new SkillCraftCommand(xpService, curve, trees).register();
    }
}