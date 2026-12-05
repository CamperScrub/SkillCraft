# SkillCraft

A Fabric mod for Minecraft 26.3 that adds RuneScape-style skills — **Mining**, **Woodcutting**,
**Excavation**, **Herbalism** and **Swordsmanship** — each levelling from 0 to 1000, with passives that grow with
level, a super ability, and a 150-point skill tree per skill.

## Building and testing

Requires JDK 25.

```sh
./gradlew build        # compiles main, client and test source sets, runs the tests, builds the jar
./gradlew test         # tests only
./gradlew runClient    # a development client
```

Server owners can tune almost every number in `config/skillcraft.json` (written with defaults on
first start; `/skillcraft reload` re-reads it and sends it to every player).

## How the code is organised

`SkillCraft` (server and common) and `SkillCraftClient` (client only) are the **composition
roots**: the only places that create services and wire features together. Everything else gets
its dependencies through its constructor, so each class can be read and tested on its own.

| Package | What lives there |
| --- | --- |
| `skill` | The `Skill` enum, `LevelSteps` (unlock-at-N, step-every-M) and one sub-package per skill with its passives, perks, tags, XP table and `*Nodes` ids |
| `tree` | Skill tree definitions (`SkillTrees`), the buying rules (`TreeRules`, pure) and `TreeService`, which applies them to players |
| `xp` | The XP curve, XP rules (pure) and `XpService` |
| `ability` | Super abilities: `AbilityService` runs every player's timers; `GatheringAbility` is the base for the three gathering ones |
| `perk` | Reusable perk mechanics: `CooldownKeyActive` (V-key actives), `AreaBreaker` (3×3 capstones), `BlockHighlighter` (outlines through walls), `ChainBreaker`, `AbilityExtender`, node-rank Yield/speed/durability |
| `drops` | `NaturalBreak` (the one "does this break count" rule and the drops hook) and `RecipeResults` |
| `yield`, `proc` | Yield maths and the pseudo-random proc roller |
| `world` | Block geometry shared by perks (`BlockShapes`) |
| `feedback` | Everything players see and hear: messages, titles, particles, number formatting |
| `network` | Payload records and `SkillCraftPayloads`, the whole protocol in one place |
| `data` | Attachments saved on players, chunks and mobs |
| `event`, `mixin` | Custom Fabric events and the mixins that fire them |
| `config` | `config/skillcraft.json` and its sync to clients |

Conventions worth knowing before changing things:

- **Pure logic is kept apart from Minecraft.** Classes documented as "Pure logic" (rules, maths,
  timers, layouts) don't touch game state, so they're covered by plain JUnit tests.
- **Config values are read fresh** through small static accessors, so `/skillcraft reload` applies
  without rebuilding anything.
- **Nodes are `NodeRef`s.** Each node is declared once, in its skill's `*Nodes` class, as a
  `NodeRef` that carries its skill, and code passes that around rather than a skill and an id.
  Node ids are saved in worlds, so never rename one after release.
- **Listener order matters** where several features use the same event (most importantly the loot
  handlers around Yield). `SkillCraft.onInitialize` documents the order and keeps it in one place.
- **Mixins can't take constructor arguments**, so the few things a mixin needs (`BreakSpeedBoosts`,
  `BlockXpBoosts`, `DurabilitySavers`, `CritPerks`, `Archaeologist`) are static registries that
  only the composition roots write to.

## Configuration

Settings live in `config/skillcraft.json`, written with the defaults on first start. The server's
copy is sent to every player, and `/skillcraft reload` (operators only) applies edits without a
restart. Leave a value out to keep its default. A value outside its allowed range (a negative
number, a chance above 1, an oversized radius) is reported in the log and the whole file falls
back to the defaults until it's fixed. Chances and percentages are fractions: 0.05 is 5%.

<details><summary><code>general</code></summary>

| Option | Default | Notes |
| --- | --- | --- |
| `milestoneAnnouncements` | true | Server-wide chat line when someone reaches a milestone (250, 500, 750). |
| `masteryAnnouncements` | true | Server-wide chat line when someone masters a skill (1000). |
| `milestoneFireworks` | true | Fireworks around the player at milestones. |
| `respecLevelsWorth` | 30 | A respec costs this many levels' worth of vanilla XP, counted from level 0. |

</details>

<details><summary><code>xp</code></summary>

| Option | Default | Notes |
| --- | --- | --- |
| `curveBase` | 1000 | The XP curve: XP needed for level 1, how fast it grows, and the steep tail near 1000. |
| `curveSlope` | 8.5 |  |
| `curveTailSize` | 55 |  |
| `curveTailDoubling` | 111 |  |
| `killBonusFactor` | 0.5 | Kill bonus as a share of the mob's (capped) health XP. 0 turns it off. |
| `farmXpFactor` | 0.5 | XP from spawner, portal and enderman-farm mobs, as a share of normal. |

</details>

<details><summary><code>abilities</code></summary>

| Option | Default | Notes |
| --- | --- | --- |
| `cooldownSeconds` | 240 |  |
| `readiedSeconds` | 4 | How long an ability stays readied waiting for the first block or hit. |
| `speedMultiplier` | 45 | Break speed multiplier while a gathering ability runs. |
| `yieldPerStep` | 5 | Bonus Yield per growing-effect step (every 50 levels) while a gathering ability runs. |
| `gigaDrillTreasureFind` | 100 | Treasure Find while Giga Drill Breaker runs (100 doubles every tier). |
| `lumberFrenzyOrbChance` | 0.15 | Chance per log for Lumber Frenzy's XP orbs. |
| `oreSenseRadius` | 12 | Ore Sense's reach in blocks while Super Breaker runs. |
| `masteryCooldownMultiplier` | 0.5 | Mastery multiplies the cooldown by this (0.5 halves it). |
| `quickRecoveryPerRank` | 0.10 | Quick Recovery: cooldown taken off per rank. |
| `extendedSecondsPerRank` | 3 | Extended Breaker / Frenzy / Drill / Strikes: seconds added per rank. |

</details>

<details><summary><code>passives</code></summary>

| Option | Default | Notes |
| --- | --- | --- |
| `yieldPerLevel` | 0.1 | Bountiful Veins and Timber Yield: Yield per level (0.1 is 100 at level 1000). |
| `luckyStrikeBase` | 0.01 | Lucky Strike: chance at level 400, then added every 100 levels. |
| `luckyStrikePerStep` | 0.005 |  |
| `sweepBaseLogs` | 10 | Sweep: logs at level 400, then added every 100 levels. |
| `sweepLogsPerStep` | 10 |  |
| `treasureStartFraction` | 0.1 | Treasure Hunter: how strong the rarer tiers start at level 0 (they grow to full at 1000). |
| `refinedSecondFindBase` | 0.2 | Refined Finds: chances at level 400, then added every 100 levels. |
| `refinedSecondFindPerStep` | 0.05 |  |
| `refinedUpgradeBase` | 0.1 |  |
| `refinedUpgradePerStep` | 0.025 |  |
| `ruptureChanceBase` | 0.1 | Rupture: chance and tick damage at level 0, plus this much per level. |
| `ruptureChancePerLevel` | 0.0004 |  |
| `ruptureMobDamageBase` | 0.5 |  |
| `ruptureMobDamagePerLevel` | 0.0005 |  |
| `rupturePlayerDamageBase` | 0.1 |  |
| `rupturePlayerDamagePerLevel` | 0.0002 |  |
| `stabBase` | 1 | Stab: bonus damage at level 400, then added every 100 levels, and its share against players. |
| `stabPerStep` | 0.5 |  |
| `stabPlayerFactor` | 0.75 |  |
| `regrowthBase` | 0.25 | Regrowth: how grown a replanted crop comes back at level 400, as a share of one stage per 1.0. Then added every 100 levels. |
| `regrowthPerStep` | 0.25 |  |

</details>

<details><summary><code>mining</code></summary>

| Option | Default | Notes |
| --- | --- | --- |
| `richVeinsYieldPerRank` | 5 |  |
| `gemSenseYieldPerRank` | 10 |  |
| `deepslateRichesYieldPerRank` | 10 |  |
| `hardenedPicksSavePerRank` | 0.15 |  |
| `swiftStrikesSpeedPerRank` | 0.05 |  |
| `deepSenseBlocksPerRank` | 4 |  |
| `spelunkerXpPerRank` | 0.20 |  |
| `ultimineBaseBlocks` | 8 | Blocks Ultimine breaks at once with no Wider Reach |
| `ultimineBlocksPerRank` | 8 | Added per Wider Reach rank (8 + 7×8 = 64) |
| `motherlodeChanceStart` | 0.10 | Motherlode double-drop chance at Mining level 250 |
| `motherlodeChanceEnd` | 0.25 | The same chance at level 1000 |
| `jackpotChance` | 0.05 |  |
| `jackpotYield` | 200 |  |
| `magnetismRadius` | 6 |  |
| `overdriveTicksPerOre` | 10 |  |
| `overdriveMaxTicks` | 200 |  |
| `detonateRadius` | 4 |  |
| `detonateRange` | 20 |  |
| `detonateCooldownSeconds` | 60 |  |
| `deepDwellerBelowY` | 0 | Deep Dweller: below this Y, one extra cooldown tick every this many ticks (4 = 1.25×). |
| `deepDwellerEveryTicks` | 4 |  |

</details>

<details><summary><code>woodcutting</code></summary>

| Option | Default | Notes |
| --- | --- | --- |
| `bountifulLogsYieldPerRank` | 5 |  |
| `timberYield` | 50 |  |
| `hardenedAxesSavePerRank` | 0.15 |  |
| `sharpAxesSpeedPerRank` | 0.05 |  |
| `widerSweepLogsPerRank` | 10 |  |
| `forestWalkerReach` | 5 |  |
| `goldenHarvestAppleChancePerRank` | 0.05 |  |
| `goldenHarvestGoldenAppleChancePerRank` | 0.005 |  |
| `leafBonusExtraRolls` | 2 | Orchardist / Forager: extra loot rolls on leaves (2 makes those drops 3× as common). |
| `momentumTicksPerLog` | 5 |  |
| `momentumMaxTicks` | 200 |  |
| `hurlRange` | 20 |  |
| `hurlCooldownSeconds` | 30 |  |
| `greenThumbRadius` | 8 |  |
| `greenThumbFasterPerRank` | 0.25 |  |
| `sawmillPlanksPerLog` | 5 |  |

</details>

<details><summary><code>excavation</code></summary>

| Option | Default | Notes |
| --- | --- | --- |
| `treasureSenseFindPerRank` | 10 |  |
| `keenEyeSecondFindPerRank` | 0.05 |  |
| `buriedRichesMultiplier` | 2 |  |
| `treasureSwapChance` | 0.25 | Gold Digger and Fossil Hunter: chance a find of their tiers uses their table instead. |
| `hardenedShovelsSavePerRank` | 0.15 |  |
| `powerDigYieldPerRank` | 10 |  |
| `richSoilYieldPerRank` | 10 |  |
| `clayCollectorBallsPerRank` | 1 |  |
| `momentumTicksPerBlock` | 2 |  |
| `momentumMaxTicks` | 200 |  |
| `groundPoundWidth` | 5 | The crater's width in blocks (a disc this many blocks across). |
| `groundPoundDepth` | 3 |  |
| `groundPoundRange` | 20 |  |
| `groundPoundCooldownSeconds` | 60 |  |
| `dowsingRadius` | 16 |  |

</details>

<details><summary><code>herbalism</code></summary>

| Option | Default | Notes |
| --- | --- | --- |
| `plumpCropsYieldPerRank` | 5 |  |
| `rootGourdFarmerYield` | 50 | Root Farmer and Gourd Farmer: extra Yield on their crops. |
| `crossPollinationChancePerRank` | 0.03 |  |
| `mulcherSeedsPerBoneMeal` | 8 | Mulcher: spare seeds that make one bone meal. |
| `bumperCropChance` | 0.05 | Bumper Crop: chance of a big harvest. |
| `bumperCropYield` | 400 | The extra Yield it adds (400 makes it 5×). |
| `growthPulseEveryTicks` | 20 | Verdant Surge's growth pulse: how often (ticks). |
| `growthPulseChance` | 0.2 | How likely a pulse is. |
| `growthPulseRadius` | 3 | How far it reaches, in blocks. |
| `sunlitSurgeRadiusPerRank` | 1 |  |
| `patchRadius` | 1 | Broad Strokes and Wide Reap: blocks each side of the crop. |
| `widerStrokesRadiusPerRank` | 1 |  |
| `harvestRushTicksPerCrop` | 2 |  |
| `harvestRushMaxTicks` | 200 |  |
| `wideTillRadiusPerRank` | 1 |  |
| `thriftyFertilizerChance` | 0.5 | Thrifty Fertilizer: chance a bone meal on a crop isn't used up. |

</details>

<details><summary><code>swordsmanship</code></summary>

| Option | Default | Notes |
| --- | --- | --- |
| `cripplingCutsSlow` | 0.2 |  |
| `bladeDancerCrit` | 2.0 |  |
| `bladeDancerEvery` | 3 |  |
| `exsanguinateHealth` | 0.15 |  |
| `deepCutsChancePerRank` | 0.03 |  |
| `openWoundsDamagePerRank` | 0.2 |  |
| `lingeringWoundsLonger` | 0.5 |  |
| `thinBloodDamage` | 0.1 |  |
| `hardenedBladesSavePerRank` | 0.15 |  |
| `keenEdgeCritPerRank` | 0.05 |  |
| `swiftBladeSpeedPerRank` | 0.03 |  |
| `executionerDamagePerRank` | 0.05 |  |
| `executionerHealth` | 0.3 |  |
| `riposteDamage` | 0.15 |  |
| `riposteWindowSeconds` | 5 |  |
| `lungeDamage` | 2 |  |
| `lungeHealth` | 0.8 |  |
| `wideSpreadTargetsPerRank` | 1 |  |
| `wideSpreadReachPerRank` | 1 |  |
| `bloodrushTicksPerHit` | 10 |  |
| `bloodrushMaxTicks` | 200 |  |
| `whirlwindRadius` | 4 |  |
| `whirlwindCooldownSeconds` | 60 |  |

</details>

## License

CC0-1.0, see `LICENSE`.
