package com.camperscrub.skillcraft;

import com.camperscrub.skillcraft.ability.AbilityMessages;
import com.camperscrub.skillcraft.ability.AbilityService;
import com.camperscrub.skillcraft.ability.AbilityYield;
import com.camperscrub.skillcraft.ability.BreakSpeedBoosts;
import com.camperscrub.skillcraft.ability.SuperAbilities;
import com.camperscrub.skillcraft.ability.SuperAbility;
import com.camperscrub.skillcraft.command.SkillCraftCommand;
import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.config.ConfigSync;
import com.camperscrub.skillcraft.data.AttachmentSpawnOriginTracker;
import com.camperscrub.skillcraft.data.ChunkPlacedBlockTracker;
import com.camperscrub.skillcraft.data.PlacedBlockTracker;
import com.camperscrub.skillcraft.data.SavedCooldowns;
import com.camperscrub.skillcraft.data.SkillAttachments;
import com.camperscrub.skillcraft.data.SpawnOriginTracker;
import com.camperscrub.skillcraft.event.AbilityEventHandler;
import com.camperscrub.skillcraft.event.BlockBreakXpHandler;
import com.camperscrub.skillcraft.event.BlockPlacedCallback;
import com.camperscrub.skillcraft.event.CombatXpHandler;
import com.camperscrub.skillcraft.event.MobSpawnedCallback;
import com.camperscrub.skillcraft.event.PlacedBlockCleanup;
import com.camperscrub.skillcraft.event.PlacedBlockPistonHandler;
import com.camperscrub.skillcraft.event.TreeEventHandler;
import com.camperscrub.skillcraft.feedback.AbilityEffects;
import com.camperscrub.skillcraft.feedback.ActionBar;
import com.camperscrub.skillcraft.feedback.CapstoneMessages;
import com.camperscrub.skillcraft.feedback.LevelUpFeedback;
import com.camperscrub.skillcraft.feedback.MilestoneFireworks;
import com.camperscrub.skillcraft.feedback.PassiveMessages;
import com.camperscrub.skillcraft.feedback.QueuedActionBar;
import com.camperscrub.skillcraft.network.AbilityStatusSender;
import com.camperscrub.skillcraft.network.OreSensePayload;
import com.camperscrub.skillcraft.network.SkillCraftPayloads;
import com.camperscrub.skillcraft.network.VersionCheck;
import com.camperscrub.skillcraft.particle.SkillCraftParticles;
import com.camperscrub.skillcraft.perk.AbilityExtender;
import com.camperscrub.skillcraft.perk.ActiveNodeYield;
import com.camperscrub.skillcraft.perk.BlockXpBoosts;
import com.camperscrub.skillcraft.perk.ChainBreaker;
import com.camperscrub.skillcraft.perk.DurabilitySavers;
import com.camperscrub.skillcraft.perk.KeyActive;
import com.camperscrub.skillcraft.perk.KeyActiveService;
import com.camperscrub.skillcraft.perk.NodeDurabilitySaver;
import com.camperscrub.skillcraft.perk.NodeSpeedBoost;
import com.camperscrub.skillcraft.perk.NodeYield;
import com.camperscrub.skillcraft.perk.TreeAbilityTuning;
import com.camperscrub.skillcraft.proc.ChanceSource;
import com.camperscrub.skillcraft.proc.ProcRoller;
import com.camperscrub.skillcraft.proc.PseudoRandomProcRoller;
import com.camperscrub.skillcraft.skill.SharedNodes;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.skill.SteppedPassives;
import com.camperscrub.skillcraft.skill.excavation.Archaeologist;
import com.camperscrub.skillcraft.skill.excavation.ClayCollector;
import com.camperscrub.skillcraft.skill.excavation.Dowsing;
import com.camperscrub.skillcraft.skill.excavation.ExcavationNodes;
import com.camperscrub.skillcraft.skill.excavation.ExcavationTags;
import com.camperscrub.skillcraft.skill.excavation.ExcavationXp;
import com.camperscrub.skillcraft.skill.excavation.GigaDrillBreaker;
import com.camperscrub.skillcraft.skill.excavation.Glassblower;
import com.camperscrub.skillcraft.skill.excavation.GroundPound;
import com.camperscrub.skillcraft.skill.excavation.PathMaker;
import com.camperscrub.skillcraft.skill.excavation.TreasureFeedback;
import com.camperscrub.skillcraft.skill.excavation.TreasureGround;
import com.camperscrub.skillcraft.skill.excavation.TreasureHunterHandler;
import com.camperscrub.skillcraft.skill.excavation.TreasureTableSwap;
import com.camperscrub.skillcraft.skill.excavation.TreasureTier;
import com.camperscrub.skillcraft.skill.excavation.WideDig;
import com.camperscrub.skillcraft.skill.mining.DeepDweller;
import com.camperscrub.skillcraft.skill.mining.Detonate;
import com.camperscrub.skillcraft.skill.mining.Jackpot;
import com.camperscrub.skillcraft.skill.mining.LuckyStrikeDropHandler;
import com.camperscrub.skillcraft.skill.mining.LuckyStrikeList;
import com.camperscrub.skillcraft.skill.mining.Magnetism;
import com.camperscrub.skillcraft.skill.mining.MiningNodes;
import com.camperscrub.skillcraft.skill.mining.MiningTags;
import com.camperscrub.skillcraft.skill.mining.MiningXp;
import com.camperscrub.skillcraft.skill.mining.OreSense;
import com.camperscrub.skillcraft.skill.mining.Overdrive;
import com.camperscrub.skillcraft.skill.mining.SmeltersTouch;
import com.camperscrub.skillcraft.skill.mining.Spelunker;
import com.camperscrub.skillcraft.skill.mining.TunnelBore;
import com.camperscrub.skillcraft.skill.mining.Motherlode;
import com.camperscrub.skillcraft.skill.mining.Ultimine;
import com.camperscrub.skillcraft.skill.mining.UltimineSelections;
import com.camperscrub.skillcraft.skill.swordsmanship.Bloodrush;
import com.camperscrub.skillcraft.skill.swordsmanship.CritPerks;
import com.camperscrub.skillcraft.skill.swordsmanship.DuelistPerks;
import com.camperscrub.skillcraft.skill.swordsmanship.RuptureHandler;
import com.camperscrub.skillcraft.skill.swordsmanship.StabHandler;
import com.camperscrub.skillcraft.skill.swordsmanship.SwiftBlade;
import com.camperscrub.skillcraft.skill.swordsmanship.SwordsmanshipNodes;
import com.camperscrub.skillcraft.skill.swordsmanship.SwordsmanshipXp;
import com.camperscrub.skillcraft.skill.swordsmanship.Whirlwind;
import com.camperscrub.skillcraft.skill.herbalism.BroadStrokes;
import com.camperscrub.skillcraft.skill.herbalism.BumperCrop;
import com.camperscrub.skillcraft.skill.herbalism.GatedYield;
import com.camperscrub.skillcraft.skill.herbalism.GrowthPulse;
import com.camperscrub.skillcraft.skill.herbalism.HarvestDrops;
import com.camperscrub.skillcraft.skill.herbalism.HarvestRush;
import com.camperscrub.skillcraft.skill.herbalism.Harvester;
import com.camperscrub.skillcraft.skill.herbalism.HerbalismNodes;
import com.camperscrub.skillcraft.skill.herbalism.HerbalismTags;
import com.camperscrub.skillcraft.skill.herbalism.HerbalismXp;
import com.camperscrub.skillcraft.skill.herbalism.LightStep;
import com.camperscrub.skillcraft.skill.herbalism.ReapHandler;
import com.camperscrub.skillcraft.skill.herbalism.ThriftyFertilizer;
import com.camperscrub.skillcraft.skill.herbalism.WideTill;
import com.camperscrub.skillcraft.skill.woodcutting.GoldenHarvest;
import com.camperscrub.skillcraft.skill.woodcutting.GreenThumb;
import com.camperscrub.skillcraft.skill.woodcutting.Hurl;
import com.camperscrub.skillcraft.skill.woodcutting.LeafBonus;
import com.camperscrub.skillcraft.skill.woodcutting.Heartwood;
import com.camperscrub.skillcraft.skill.woodcutting.LeafFall;
import com.camperscrub.skillcraft.skill.woodcutting.LumberFrenzyOrbs;
import com.camperscrub.skillcraft.skill.woodcutting.MushroomLogger;
import com.camperscrub.skillcraft.skill.woodcutting.Replanter;
import com.camperscrub.skillcraft.skill.woodcutting.Sawmill;
import com.camperscrub.skillcraft.skill.woodcutting.SweepHandler;
import com.camperscrub.skillcraft.skill.woodcutting.Timber;
import com.camperscrub.skillcraft.skill.woodcutting.WoodcuttingNodes;
import com.camperscrub.skillcraft.skill.woodcutting.WoodcuttingTags;
import com.camperscrub.skillcraft.skill.woodcutting.WoodcuttingXp;
import com.camperscrub.skillcraft.tree.SkillPointRules;
import com.camperscrub.skillcraft.tree.TreeRules;
import com.camperscrub.skillcraft.tree.TreeService;
import com.camperscrub.skillcraft.xp.CombatXpRules;
import com.camperscrub.skillcraft.xp.ConfiguredXpCurve;
import com.camperscrub.skillcraft.xp.SkillLevels;
import com.camperscrub.skillcraft.xp.XpCurve;
import com.camperscrub.skillcraft.xp.XpRules;
import com.camperscrub.skillcraft.xp.XpService;
import com.camperscrub.skillcraft.yield.LevelYield;
import com.camperscrub.skillcraft.yield.YieldDropHandler;
import com.camperscrub.skillcraft.yield.YieldRoller;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

public class SkillCraft implements ModInitializer {
    public static final String MOD_ID = "skillcraft";

    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    /**
     * The services almost every feature is built from, made once at startup. Server side only
     * (the client builds its own in {@code SkillCraftClient}).
     */
    private record Core(XpCurve curve, XpService xp, SkillLevels levels, TreeService trees, AbilityService abilities,
                        PlacedBlockTracker placedBlocks, ChainBreaker chain, ProcRoller procs, ActionBar actionBar) {
    }

    /**
     * The composition root: builds every service and feature and hooks them into the game.
     *
     * <p>Registration order matters where features listen to the same event, so the sections
     * below run in a fixed order. In particular, loot handlers that change what drops
     * (Smelter's Touch, Glassblower, Clay Collector) register before Yield copies the drops, and
     * Sawmill and Lucky Strike after it; the Duelist damage nodes register before Stab, so their
     * percentages don't multiply Stab's bonus; and saved cooldowns are restored before anything
     * sends them to a joining player.
     */
    @Override
    public void onInitialize() {
        SkillCraftPayloads.register(); // first: every receiver below needs its payload type
        VersionCheck.register();
        SkillAttachments.init();
        SkillCraftParticles.register();

        Core core = createCore();
        registerTreasureHunter(core);
        registerXpSources(core);
        SweepHandler sweep = new SweepHandler(core.levels(), core.trees(), core.chain(), core.placedBlocks(),
                List.of(new Replanter(core.trees()), new GoldenHarvest(core.trees(), core.procs())));
        sweep.register();
        Harvester harvester = new Harvester(core.levels());
        UltimineSelections ultimineSelections = new UltimineSelections();
        ultimineSelections.register();
        Ultimine ultimine = new Ultimine(core.trees(), ultimineSelections, core.chain());
        registerDropHandlers(core, sweep, harvester, ultimine);
        registerMiningPerks(core, ultimine);
        registerWoodcuttingPerks(core);
        registerExcavationPerks(core);
        registerHerbalismPerks(core, harvester);
        RuptureHandler rupture = registerSwordsmanshipPerks(core);
        registerKeyActives(core, sweep, rupture);

        ConfigSync.register();
        new SkillCraftCommand(core.xp(), core.curve(), core.trees()).register();
    }

    /** XP, levels, trees, super abilities, placed-block tracking, procs and the action bar. */
    private static Core createCore() {
        XpCurve curve = new ConfiguredXpCurve();
        SkillPointRules pointRules = new SkillPointRules();
        MilestoneFireworks fireworks = new MilestoneFireworks(curve.maxLevel());
        fireworks.register();
        QueuedActionBar actionBar = new QueuedActionBar();
        actionBar.register();
        List<SuperAbility> superAbilities = SuperAbilities.ALL;
        XpService xpService = new XpService(new XpRules(curve), List.of(
                new LevelUpFeedback(pointRules, fireworks, curve.maxLevel()),
                new PassiveMessages(SteppedPassives.all(), actionBar),
                new AbilityMessages(superAbilities, actionBar),
                new CapstoneMessages(actionBar)));
        SkillLevels levels = (player, skill) -> curve.levelForXp(xpService.skillsOf(player).xp(skill));
        TreeService trees = new TreeService(new TreeRules(pointRules), levels);
        new TreeEventHandler(trees, actionBar).register();
        AbilityService abilities = new AbilityService(superAbilities, levels, new AbilityStatusSender(),
                new AbilityEffects((player, ability) ->
                        trees.hasCapstone(player, SharedNodes.mastery(ability.skill()))),
                new TreeAbilityTuning(trees));
        new AbilityEventHandler(abilities).register();
        BreakSpeedBoosts.register((player, state) ->
                player instanceof ServerPlayer serverPlayer ? abilities.breakSpeedMultiplier(serverPlayer, state) : 1);

        PlacedBlockTracker placedBlocks = new ChunkPlacedBlockTracker();
        BlockPlacedCallback.EVENT.register(placedBlocks::markPlaced);
        new PlacedBlockCleanup(placedBlocks).register();
        new PlacedBlockPistonHandler(placedBlocks).register();

        ProcRoller procs = new PseudoRandomProcRoller(ChanceSource.of(RandomSource.create()));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> procs.forget(handler.getPlayer().getUUID()));

        return new Core(curve, xpService, levels, trees, abilities, placedBlocks, new ChainBreaker(), procs, actionBar);
    }

    /**
     * Excavation's level 0 passive, with the tree nodes that plug into it: Treasure Sense, Keen
     * Eye, Buried Riches, Gold Digger and Fossil Hunter.
     */
    private static void registerTreasureHunter(Core core) {
        TreeService trees = core.trees();
        AbilityService abilities = core.abilities();
        SuperAbility gigaDrillBreaker = SuperAbilities.GIGA_DRILL_BREAKER;
        new TreasureHunterHandler(
                Stream.of("farmland", "forest_floor", "desert", "riverbed", "clay", "swamp", "nether")
                        .map(TreasureGround::of).toList(),
                List.of(
                        player -> abilities.isActive(player, gigaDrillBreaker) ? GigaDrillBreaker.treasureFind() : 0,
                        player -> trees.rank(player, ExcavationNodes.TREASURE_SENSE)
                                * ExcavationNodes.treasureSenseFind()),
                List.of(
                        // Keen Eye adds, then Buried Riches doubles the total during Giga Drill Breaker.
                        (player, chance) -> chance + trees.rank(player, ExcavationNodes.KEEN_EYE)
                                * ExcavationNodes.keenEyeSecondFind(),
                        (player, chance) -> abilities.isActive(player, gigaDrillBreaker)
                                && trees.hasCapstone(player, ExcavationNodes.BURIED_RICHES)
                                ? chance * ExcavationNodes.buriedRichesMultiplier() : chance),
                List.of(
                        TreasureTableSwap.of(trees, ExcavationNodes.GOLD_DIGGER,
                                Set.of(TreasureTier.COMMON, TreasureTier.UNCOMMON)),
                        TreasureTableSwap.of(trees, ExcavationNodes.FOSSIL_HUNTER, Set.of(TreasureTier.COMMON))),
                core.levels(), core.xp(), core.placedBlocks(), new TreasureFeedback(core.actionBar()),
                ChanceSource.of(RandomSource.create())).register();
    }

    /** Skill XP from breaking blocks and from sword fights. */
    private static void registerXpSources(Core core) {
        new BlockBreakXpHandler(core.xp(), core.placedBlocks(),
                List.of(MiningXp.table(), WoodcuttingXp.table(), ExcavationXp.table(), HerbalismXp.table())).register();

        SpawnOriginTracker spawnOrigins = new AttachmentSpawnOriginTracker();
        MobSpawnedCallback.EVENT.register(spawnOrigins::record);
        new CombatXpHandler(core.xp(), new CombatXpRules(() -> Config.get().xp.killBonusFactor),
                SwordsmanshipXp.mobTable(), spawnOrigins).register();
    }

    /**
     * Everything that changes a natural block's drops, in the order it must run: cooking and
     * extra items first, then Yield copies the result, then Sawmill turns logs (Yield's copies
     * included) into planks, then Lucky Strike adds its bonus item, which Yield never copies.
     */
    private static void registerDropHandlers(Core core, SweepHandler sweep, Harvester harvester, Ultimine ultimine) {
        TreeService trees = core.trees();
        AbilityService abilities = core.abilities();
        SkillLevels levels = core.levels();
        PlacedBlockTracker placedBlocks = core.placedBlocks();

        new SmeltersTouch(trees, placedBlocks).register();
        new Glassblower(trees, placedBlocks).register();
        new ClayCollector(trees, placedBlocks).register();
        new YieldDropHandler(List.of(
                new LevelYield(Skill.MINING, MiningTags.MINING_YIELD, levels),        // Bountiful Veins
                new NodeYield(trees, MiningNodes.RICH_VEINS, MiningNodes::richVeinsYield, MiningTags.MINING_YIELD),
                new NodeYield(trees, MiningNodes.GEM_SENSE, MiningNodes::gemSenseYield, MiningTags.GEM_ORES),
                new NodeYield(trees, MiningNodes.DEEPSLATE_RICHES, MiningNodes::deepslateRichesYield,
                        MiningTags.DEEPSLATE_ORES),
                new Jackpot(trees, core.procs(), core.actionBar()),
                new Motherlode(trees, ultimine, core.procs(), core.actionBar()),
                new LevelYield(Skill.WOODCUTTING, WoodcuttingTags.WOODCUTTING_YIELD, levels), // Timber Yield
                new NodeYield(trees, WoodcuttingNodes.BOUNTIFUL_LOGS,
                        WoodcuttingNodes::bountifulLogsYield, WoodcuttingTags.WOODCUTTING_YIELD),
                new Timber(trees, sweep),
                new Heartwood(trees, sweep, core.procs(), core.actionBar()),
                new AbilityYield(SuperAbilities.SUPER_BREAKER, MiningTags.MINING_YIELD, abilities, levels),
                new AbilityYield(SuperAbilities.LUMBER_FRENZY, WoodcuttingTags.WOODCUTTING_YIELD, abilities, levels),
                new AbilityYield(SuperAbilities.GIGA_DRILL_BREAKER, ExcavationTags.EXCAVATION_YIELD, abilities, levels),
                new NodeYield(trees, ExcavationNodes.RICH_SOIL, ExcavationNodes::richSoilYield,
                        ExcavationTags.EXCAVATION_YIELD),
                new ActiveNodeYield(abilities, SuperAbilities.GIGA_DRILL_BREAKER, trees, ExcavationNodes.POWER_DIG,
                        ExcavationNodes::powerDigYield, ExcavationTags.EXCAVATION_YIELD),
                new GatedYield(new LevelYield(Skill.HERBALISM, HerbalismTags.YIELD, levels)), // Abundance
                new GatedYield(new NodeYield(trees, HerbalismNodes.PLUMP_CROPS,
                        HerbalismNodes::plumpCropsYield, HerbalismTags.YIELD)),
                new GatedYield(new NodeYield(trees, HerbalismNodes.ROOT_FARMER,
                        HerbalismNodes::farmerYield, HerbalismTags.ROOT_CROPS)),
                new GatedYield(new NodeYield(trees, HerbalismNodes.GOURD_FARMER,
                        HerbalismNodes::farmerYield, HerbalismTags.GOURDS)),
                new GatedYield(new AbilityYield(SuperAbilities.VERDANT_SURGE, HerbalismTags.YIELD, abilities, levels)),
                new BumperCrop(trees, core.procs(), core.actionBar())
        ), new YieldRoller(core.procs()), placedBlocks).register();
        new Sawmill(trees, placedBlocks).register();
        new HarvestDrops(trees, harvester, core.procs(), placedBlocks).register();
        new LuckyStrikeDropHandler(
                Stream.of("stone", "deepslate", "netherrack").map(LuckyStrikeList::of).toList(),
                levels, core.procs(), placedBlocks).register();
    }

    /** Ultimine, Ore Sense and the Mining tree (its Yield nodes, Jackpot, Motherlode and Smelter's Touch are drop handlers). */
    private static void registerMiningPerks(Core core, Ultimine ultimine) {
        TreeService trees = core.trees();
        AbilityService abilities = core.abilities();
        SuperAbility superBreaker = SuperAbilities.SUPER_BREAKER;
        new OreSense(abilities, superBreaker, core.placedBlocks(),
                (player, ores) -> SkillCraftPayloads.send(player, new OreSensePayload(ores)),
                player -> trees.rank(player, MiningNodes.DEEP_SENSE) * MiningNodes.deepSenseBlocks())
                .register();
        ultimine.register();
        TunnelBore.create(abilities, superBreaker, trees, core.chain(), core.placedBlocks()).register();
        Overdrive.create(abilities, superBreaker, trees, core.placedBlocks()).register();
        new Magnetism(trees).register();
        new DeepDweller(abilities, superBreaker, trees).register();
        BlockXpBoosts.register(new Spelunker(trees));
        DurabilitySavers.register(new NodeDurabilitySaver(trees, MiningNodes.HARDENED_PICKS,
                MiningNodes::hardenedPicksSave, ItemTags.PICKAXES));
        // Common code, so the client works out the same mining speed as the server.
        BreakSpeedBoosts.register(new NodeSpeedBoost(trees, MiningNodes.SWIFT_STRIKES,
                MiningNodes::swiftStrikesSpeed, ItemTags.PICKAXES, BlockTags.MINEABLE_WITH_PICKAXE));
    }

    /**
     * Lumber Frenzy's orbs and the Woodcutting tree (Bountiful Logs, Timber! and Sawmill are drop
     * handlers; Wider Sweep, Forest Walker, Replanter and Golden Harvest are part of Sweep).
     */
    private static void registerWoodcuttingPerks(Core core) {
        TreeService trees = core.trees();
        PlacedBlockTracker placedBlocks = core.placedBlocks();
        new LumberFrenzyOrbs(core.abilities(), SuperAbilities.LUMBER_FRENZY, placedBlocks, core.procs()).register();
        new LeafFall(placedBlocks).register();
        new LeafBonus(trees, placedBlocks).register();
        new MushroomLogger(trees, core.chain(), placedBlocks).register();
        new GreenThumb(trees).register();
        new AbilityExtender(core.abilities(), SuperAbilities.LUMBER_FRENZY, trees, WoodcuttingNodes.MOMENTUM,
                WoodcuttingTags.WOODCUTTING_YIELD, WoodcuttingNodes::momentumTicksPerLog,
                WoodcuttingNodes::momentumMaxTicks, placedBlocks).register();
        DurabilitySavers.register(new NodeDurabilitySaver(trees, WoodcuttingNodes.HARDENED_AXES,
                WoodcuttingNodes::hardenedAxesSave, ItemTags.AXES));
        BreakSpeedBoosts.register(new NodeSpeedBoost(trees, WoodcuttingNodes.SHARP_AXES,
                WoodcuttingNodes::sharpAxesSpeed, ItemTags.AXES, BlockTags.MINEABLE_WITH_AXE));
    }

    /**
     * The Excavation tree (the treasure nodes are part of Treasure Hunter; Rich Soil, Power Dig,
     * Glassblower and Clay Collector are drop handlers).
     */
    private static void registerExcavationPerks(Core core) {
        TreeService trees = core.trees();
        new Dowsing(trees).register();
        WideDig.create(core.abilities(), SuperAbilities.GIGA_DRILL_BREAKER, trees, core.chain(), core.placedBlocks())
                .register();
        new PathMaker(trees).register();
        Archaeologist.install(trees);
        new AbilityExtender(core.abilities(), SuperAbilities.GIGA_DRILL_BREAKER, trees, ExcavationNodes.MOMENTUM,
                ExcavationTags.EXCAVATION_YIELD, ExcavationNodes::momentumTicksPerBlock,
                ExcavationNodes::momentumMaxTicks, core.placedBlocks()).register();
        DurabilitySavers.register(new NodeDurabilitySaver(trees, ExcavationNodes.HARDENED_SHOVELS,
                ExcavationNodes::hardenedShovelsSave, ItemTags.SHOVELS));
    }

    /**
     * Herbalism's right-click (Reap), Verdant Surge and the tree. Mulcher, Cross-Pollination and
     * Gatherer's Pouch are drop handlers, and the Yield nodes are Yield sources.
     */
    private static void registerHerbalismPerks(Core core, Harvester harvester) {
        TreeService trees = core.trees();
        SuperAbility surge = SuperAbilities.VERDANT_SURGE;
        new ReapHandler(harvester, core.abilities(), surge, trees).register();
        new BroadStrokes(core.abilities(), surge, trees, core.chain(), harvester).register();
        new GrowthPulse(core.abilities(), surge, trees).register();
        new HarvestRush(core.abilities(), surge, trees).register();
        new WideTill(trees).register();
        LightStep.install(trees);
        ThriftyFertilizer.install(trees);
    }

    /**
     * Swordsmanship's passives and tree. The Duelist damage nodes go before Stab, so their
     * percentages don't multiply Stab's bonus.
     *
     * @return the bleed handler, which Whirlwind needs
     */
    private static RuptureHandler registerSwordsmanshipPerks(Core core) {
        TreeService trees = core.trees();
        SuperAbility serratedStrikes = SuperAbilities.SERRATED_STRIKES;
        RuptureHandler rupture = new RuptureHandler(core.levels(), core.procs(), core.abilities(), serratedStrikes,
                trees);
        rupture.register();
        new DuelistPerks(trees).register();
        new StabHandler(core.levels()).register();
        CritPerks.install(trees);
        new SwiftBlade(trees).register();
        new Bloodrush(core.abilities(), serratedStrikes, trees).register();
        DurabilitySavers.register(new NodeDurabilitySaver(trees, SwordsmanshipNodes.HARDENED_BLADES,
                SwordsmanshipNodes::hardenedBladesSave, ItemTags.SWORDS));
        return rupture;
    }

    /** The four V-key actives and their saved cooldowns. */
    private static void registerKeyActives(Core core, SweepHandler sweep, RuptureHandler rupture) {
        TreeService trees = core.trees();
        List<KeyActive> keyActives = List.of(
                new Detonate(trees, core.chain(), core.placedBlocks(), core.actionBar()),
                new Hurl(trees, sweep, core.placedBlocks(), core.actionBar()),
                new GroundPound(trees, core.chain(), core.placedBlocks(), core.actionBar()),
                new Whirlwind(trees, rupture, core.actionBar()));
        // Before KeyActiveService, so a rejoining player's cooldowns are back before they're sent.
        SavedCooldowns.register(core.abilities(), keyActives);
        new KeyActiveService(keyActives).register();
    }
}
