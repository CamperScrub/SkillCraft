package com.camperscrub.skillcraft.config;

/**
 * Every number and switch a server owner can tune, as saved in {@code config/skillcraft.json}.
 * The defaults here are the design doc's values. Each section is a plain object, so Gson fills in
 * what the file has and keeps the default for anything missing; saving writes every field back, so
 * a new option shows up in the file on the next start.
 *
 * <p>Read it through {@link Config#get()}: the server loads it on start and on
 * {@code /skillcraft reload}, and sends it to each player, so the HUD and skills screen show the
 * server's numbers. Skill unlock levels, the 1000 level cap and tree costs are not here: the
 * skill trees are built around them.
 */
public final class SkillCraftConfig {

    public General general = new General();
    public Xp xp = new Xp();
    public Abilities abilities = new Abilities();
    public Passives passives = new Passives();
    public Mining mining = new Mining();
    public Woodcutting woodcutting = new Woodcutting();
    public Excavation excavation = new Excavation();
    public Herbalism herbalism = new Herbalism();
    public Swordsmanship swordsmanship = new Swordsmanship();

    public static final class General {
        /** Server-wide chat line when someone reaches a milestone (250, 500, 750). */
        public boolean milestoneAnnouncements = true;
        /** Server-wide chat line when someone masters a skill (1000). */
        public boolean masteryAnnouncements = true;
        /** Fireworks around the player at milestones. */
        public boolean milestoneFireworks = true;
        /** A respec costs this many levels' worth of vanilla XP, counted from level 0. */
        public int respecLevelsWorth = 30;
    }

    public static final class Xp {
        /** The XP curve: XP needed for level 1, how fast it grows, and the steep tail near 1000. */
        public long curveBase = 1000;
        public double curveSlope = 8.5;
        public double curveTailSize = 55;
        public double curveTailDoubling = 111;
        /** Kill bonus as a share of the mob's (capped) health XP. 0 turns it off. */
        public double killBonusFactor = 0.5;
        /** XP from spawner, portal and enderman-farm mobs, as a share of normal. */
        public double farmXpFactor = 0.5;
    }

    public static final class Abilities {
        public int cooldownSeconds = 240;
        /** How long an ability stays readied waiting for the first block or hit. */
        public int readiedSeconds = 4;
        /** Break speed multiplier while a gathering ability runs. */
        public double speedMultiplier = 45;
        /** Bonus Yield per growing-effect step (every 50 levels) while a gathering ability runs. */
        public double yieldPerStep = 5;
        /** Treasure Find while Giga Drill Breaker runs (100 doubles every tier). */
        public double gigaDrillTreasureFind = 100;
        /** Chance per log for Lumber Frenzy's XP orbs. */
        public double lumberFrenzyOrbChance = 0.15;
        /** Ore Sense's reach in blocks while Super Breaker runs. */
        public int oreSenseRadius = 12;
        /** Mastery multiplies the cooldown by this (0.5 halves it). */
        public double masteryCooldownMultiplier = 0.5;
        /** Quick Recovery: cooldown taken off per rank. */
        public double quickRecoveryPerRank = 0.10;
        /** Extended Breaker / Frenzy / Drill / Strikes: seconds added per rank. */
        public int extendedSecondsPerRank = 3;
    }

    public static final class Passives {
        /** Bountiful Veins and Timber Yield: Yield per level (0.1 is 100 at level 1000). */
        public double yieldPerLevel = 0.1;
        /** Lucky Strike: chance at level 400, then added every 100 levels. */
        public double luckyStrikeBase = 0.01;
        public double luckyStrikePerStep = 0.005;
        /** Sweep: logs at level 400, then added every 100 levels. */
        public int sweepBaseLogs = 10;
        public int sweepLogsPerStep = 10;
        /** Treasure Hunter: how strong the rarer tiers start at level 0 (they grow to full at 1000). */
        public double treasureStartFraction = 0.1;
        /** Refined Finds: chances at level 400, then added every 100 levels. */
        public double refinedSecondFindBase = 0.2;
        public double refinedSecondFindPerStep = 0.05;
        public double refinedUpgradeBase = 0.1;
        public double refinedUpgradePerStep = 0.025;
        /** Rupture: chance and tick damage at level 0, plus this much per level. */
        public double ruptureChanceBase = 0.1;
        public double ruptureChancePerLevel = 0.0004;
        public double ruptureMobDamageBase = 0.5;
        public double ruptureMobDamagePerLevel = 0.0005;
        public double rupturePlayerDamageBase = 0.1;
        public double rupturePlayerDamagePerLevel = 0.0002;
        /** Stab: bonus damage at level 400, then added every 100 levels, and its share against players. */
        public double stabBase = 1;
        public double stabPerStep = 0.5;
        public double stabPlayerFactor = 0.75;
        /** Regrowth: how grown a replanted crop comes back, as a share of one stage per 100% (0.25 = 25%), at level 400 and then added every 100 levels. */
        public double regrowthBase = 0.25;
        public double regrowthPerStep = 0.25;
    }

    public static final class Mining {
        public double richVeinsYieldPerRank = 5;
        public double gemSenseYieldPerRank = 10;
        public double deepslateRichesYieldPerRank = 10;
        public double hardenedPicksSavePerRank = 0.15;
        public double swiftStrikesSpeedPerRank = 0.05;
        public int deepSenseBlocksPerRank = 4;
        public double spelunkerXpPerRank = 0.20;
        /** Ultimine: blocks broken at once with no Wider Reach, and what each rank adds. */
        public int ultimineBaseBlocks = 8;
        public int ultimineBlocksPerRank = 8;
        /** Motherlode: the chance an Ultimine ore drops double, at level 250 and rising evenly to level 1000. */
        public double motherlodeChanceStart = 0.10;
        public double motherlodeChanceEnd = 0.25;
        public double jackpotChance = 0.05;
        public double jackpotYield = 200;
        public double magnetismRadius = 6;
        public int overdriveTicksPerOre = 10;
        public int overdriveMaxTicks = 200;
        public int detonateRadius = 4;
        public double detonateRange = 20;
        public int detonateCooldownSeconds = 60;
        /** Deep Dweller: below this Y, one extra cooldown tick every this many ticks (4 = 1.25×). */
        public double deepDwellerBelowY = 0;
        public int deepDwellerEveryTicks = 4;
    }

    public static final class Woodcutting {
        public double bountifulLogsYieldPerRank = 5;
        public double timberYield = 50;
        /** Heartwood: the chance a log that Sweep breaks drops double, at level 250 and rising evenly to level 1000. */
        public double heartwoodChanceStart = 0.10;
        public double heartwoodChanceEnd = 0.25;
        public double hardenedAxesSavePerRank = 0.15;
        public double sharpAxesSpeedPerRank = 0.05;
        public int widerSweepLogsPerRank = 10;
        public int forestWalkerReach = 5;
        public double goldenHarvestAppleChancePerRank = 0.05;
        public double goldenHarvestGoldenAppleChancePerRank = 0.005;
        /** Orchardist / Forager: extra loot rolls on leaves (2 makes those drops 3× as common). */
        public int leafBonusExtraRolls = 2;
        public int momentumTicksPerLog = 5;
        public int momentumMaxTicks = 200;
        public double hurlRange = 20;
        public int hurlCooldownSeconds = 30;
        public int greenThumbRadius = 8;
        public double greenThumbFasterPerRank = 0.25;
        public int sawmillPlanksPerLog = 5;
    }

    public static final class Excavation {
        public double treasureSenseFindPerRank = 10;
        public double keenEyeSecondFindPerRank = 0.05;
        public double buriedRichesMultiplier = 2;
        /** Gold Digger and Fossil Hunter: chance a find of their tiers uses their table instead. */
        public double treasureSwapChance = 0.25;
        public double hardenedShovelsSavePerRank = 0.15;
        public double powerDigYieldPerRank = 10;
        public double richSoilYieldPerRank = 10;
        public int clayCollectorBallsPerRank = 1;
        public int momentumTicksPerBlock = 2;
        public int momentumMaxTicks = 200;
        /** The crater's width in blocks (a disc this many blocks across). */
        public int groundPoundWidth = 5;
        public int groundPoundDepth = 3;
        public double groundPoundRange = 20;
        public int groundPoundCooldownSeconds = 60;
        public int dowsingRadius = 16;
    }

    public static final class Herbalism {
        public double plumpCropsYieldPerRank = 5;
        /** Root Farmer and Gourd Farmer: extra Yield on their crops. */
        public double rootGourdFarmerYield = 50;
        public double crossPollinationChancePerRank = 0.03;
        /** Mulcher: spare seeds that make one bone meal. */
        public int mulcherSeedsPerBoneMeal = 8;
        /** Bumper Crop: chance of a big harvest, and the extra Yield it adds (400 makes it 5x). */
        public double bumperCropChance = 0.05;
        public double bumperCropYield = 400;
        /** Verdant Surge's growth pulse: how often (ticks), how likely, and how far (blocks). */
        public int growthPulseEveryTicks = 20;
        public double growthPulseChance = 0.2;
        public int growthPulseRadius = 3;
        public int sunlitSurgeRadiusPerRank = 1;
        /** Broad Strokes and Wide Reap patch: blocks each side of the crop, and Wider Strokes' addition per rank. */
        public int patchRadius = 1;
        public int widerStrokesRadiusPerRank = 1;
        public int harvestRushTicksPerCrop = 2;
        public int harvestRushMaxTicks = 200;
        public int wideTillRadiusPerRank = 1;
        /** Thrifty Fertilizer: chance a bone meal on a crop isn't used up. */
        public double thriftyFertilizerChance = 0.5;
    }

    public static final class Swordsmanship {
        public double cripplingCutsSlow = 0.2;
        public double bladeDancerCrit = 2.0;
        public int bladeDancerEvery = 3;
        public double exsanguinateHealth = 0.15;
        public double deepCutsChancePerRank = 0.03;
        public double openWoundsDamagePerRank = 0.2;
        public double lingeringWoundsLonger = 0.5;
        public double thinBloodDamage = 0.1;
        public double hardenedBladesSavePerRank = 0.15;
        public double keenEdgeCritPerRank = 0.05;
        public double swiftBladeSpeedPerRank = 0.03;
        public double executionerDamagePerRank = 0.05;
        public double executionerHealth = 0.3;
        public double riposteDamage = 0.15;
        public int riposteWindowSeconds = 5;
        public double lungeDamage = 2;
        public double lungeHealth = 0.8;
        public int wideSpreadTargetsPerRank = 1;
        public double wideSpreadReachPerRank = 1;
        public int bloodrushTicksPerHit = 10;
        public int bloodrushMaxTicks = 200;
        public double whirlwindRadius = 4;
        public int whirlwindCooldownSeconds = 60;
    }
}
