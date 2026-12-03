# SkillCraft code review — 3 December 2026

Reviewed: every source file in `src/main`, `src/client` and `src/test` at commit `56f76a8`
(~15,000 lines of production code, 65 test classes), plus the build files and resources.
Each change below is its own commit on top of that, with the reasoning in the commit message.

## Verdict

The codebase was already in good shape: constructor injection everywhere outside the composition
roots, pure-logic classes kept apart from Minecraft and well tested, small interfaces
(`YieldSource`, `XpListener`, `AbilityTuning`, `KeyActive`…) and thorough documentation. The
problems were the kind a fast-growing feature set produces: **families of perks written by
copying the previous one**, **knowledge spelled in several places** (node ids, the max level,
"20 ticks a second", message texts), **cross-cutting concerns spread over feature classes**
(network protocol, composition) and **a handful of real bugs**.

## How it was verified

- All three source sets (main, client, test) compiled against Minecraft 26.3, Fabric API
  0.166.2 and Fabric Loader 0.20.1 with the class tweaks Loom applies, using JDK 25 and
  `-Xlint:all`. The original build had one compiler warning; the result has **none**.
- The JUnit suite was run after every commit. Before: **392 tests, all passing**. After:
  **401 tests, all passing** (new tests for `Ticks`, `LevelSteps`, `Numbers`).
- Not done: launching the game. Mixins, Loom remapping and in-game behaviour aren't exercised
  by the unit tests, so run `./gradlew build` and the smoke test at the end before releasing.

## Bugs fixed

| Bug | Effect | Fix |
| --- | --- | --- |
| The skills screen computed the super ability's Yield bonus as `steps × 5`, ignoring `abilities.yieldPerStep` | A server that tunes the value showed players the wrong number | The screen now uses the ability's own `improvement()` text |
| `Numbers` kept one static `DecimalFormat`, which isn't thread-safe | In singleplayer the server thread (action bar) and client thread (skills screen) both format numbers, so text could be garbled | One formatter per thread (`ThreadLocal`) |
| Leaf Fall remembered queued leaves by position only | A leaf queued at some coordinates blocked the same coordinates in another dimension | Queue keyed by dimension + position |
| The "improved" message passed a `double` to `"+%s Yield"` | Players saw "+10.0 Yield" | Formatted as "+10" |
| Thousands separators used the default locale | "1.395" on a German client next to "1.5%" | `Locale.ROOT`, like the decimals |
| Some server → client sends checked `canSend`, others didn't | Inconsistent handling of clients without the mod | One `SkillCraftPayloads.send()` that always checks |
| Javadoc linked to `TreeRules#RESPEC_XP_COST`, which no longer exists, and a misplaced doc comment caused the build's only warning | Broken docs | Fixed, along with other stale notes ("task 11", "Ore Sense comes next", "the one static class in the mod"…) |

## Duplication removed (DRY)

| Before | After |
| --- | --- |
| Detonate, Hurl, Ground Pound and Whirlwind each had the same cooldown field, five boilerplate `KeyActive` methods, the same "on cooldown"/"no target" messages and owns-node check | `perk.CooldownKeyActive` (template method: subclasses implement `fire()`) |
| Tunnel Bore and Wide Dig: the same 70-line class with different tags | `perk.AreaBreaker` |
| Ore Sense and Dowsing: the same scan/refresh/clear tick loop | `perk.BlockHighlighter` |
| Super Breaker, Lumber Frenzy, Giga Drill Breaker: identical apart from id and tags | `ability.GatheringAbility` |
| Lucky Strike, Sweep, Refined Finds, Stab and the super abilities each re-implemented "unlock at N, step every M" | `skill.LevelSteps` |
| Six loot handlers repeated the `MODIFY_DROPS` + empty-check + `NaturalBreak.from` boilerplate | `NaturalBreak.listen()` |
| Smelter's Touch and Glassblower had byte-identical smelting caches (Sawmill a crafting variant) | `drops.RecipeResults` |
| Ball, crater, 3×3 ring, sphere scan and nearest-first sorting scattered across Mining classes, with Woodcutting and Excavation importing them from `skill.mining` | `world.BlockShapes` |
| "Seconds × 20", "round the countdown up, show m:ss" copied into a dozen places (plus a bare `* 20L`) | `util.Ticks` |
| Node ids typed as string literals in `SkillTrees`, `Descriptions`, `KeyActiveInfo` and `TreeAbilityTuning`, separately from the `*Nodes` constants | All use the constants (switch labels included, so the compiler checks spelling); `tree.SharedNodes` for the ids every tree shares |
| The max level 1000 defined in three classes (one of which then ignored its own constant) | `Skill.MAX_LEVEL` |
| The tree screen's "why can't I buy this" tooltip re-typed the server's message switch | `TreeMessages.refusal()` used by both |
| Respec refund computed separately by the packet handler and the command | `TreeService.respec()` returns a `RespecOutcome` with the refund |
| Title packets, sounds at a player, number formatting, HUD bars, cooldown overlays, command replies, id codecs, enum-order codecs | One helper each |

Across the 19 feature classes most affected, code went from 1,606 to 964 lines; the new shared
classes total 558 lines, most of it documentation, and are reused by every future perk of the
same kind.

## SOLID

- **Single responsibility.** The network protocol is defined in one place
  (`network.SkillCraftPayloads`) instead of being registered by seven feature classes.
  `SkillCraft.onInitialize` (180 lines) is split into ordered steps sharing a small `Core`
  record, with the listener-order rules documented once. `SkillScreen` (650 lines) loses its
  Overview tab to `SkillOverviewTab`. Client keybinds move to `client.input.SkillCraftKeys`.
  `CritPerks` cleans up after itself instead of `DuelistPerks` doing it.
- **Open/closed.** A new V-key active, 3×3 capstone, highlight perk, gathering ability, stepped
  passive or drop modifier is now a small class or a factory call, not a copy of an existing one.
- **Interface segregation.** `SuperAbility.start/end` default to no-ops (four abilities had empty
  overrides), and the gathering-only Yield text moved off the interface into `GatheringAbility`.
- **Dependency inversion** was already good and is unchanged; the composition roots stay the only
  places that create concrete services.
- Smaller fixes: a hidden temporal coupling in `DuelistPerks` (a field used to pass `now`), a
  `Map<String, long[]>` whose slots had to be remembered by position (now a `SavedCooldown`
  record), and a `boolean[]` smuggled into a lambda in the client entry point.

## Dead code removed

`LuckyStrikeMessages`, `SweepMessages`, `StabMessages`, `RefinedFindsMessages` (nothing registered
them; `PassiveMessages` replaced them), `BuyNodePayload` and its receiver (the screen only sends
`BuyNodesPayload`), `OreSenseScan` (moved), and `PlainProcRoller` (moved to the tests, its only
user). The README was still the Fabric template's and has been rewritten.

## Not changed, and recommended next steps

1. **A `NodeRef(Skill, String)` value type.** About 100 call sites pass a `Skill` and a node id
   separately (`trees.rank(player, Skill.MINING, MiningNodes.RICH_VEINS)`), so a mismatched pair
   compiles. Worth doing, but it touches most perks and the tests, so I left it as a separate
   decision.
2. **`ServerPlayerGameModeMixin`** pushes onto `BlockXpBoosts`' stack at `destroyBlock` HEAD and
   pops at RETURN. If `destroyBlock` throws, the pop is skipped and later XP boosts read a stale
   entry. A `@WrapMethod` with try/finally would make it airtight.
3. **Saved V-perk cooldowns are keyed by node id only** (`active.detonate`). That's unique today,
   but `momentum` already exists in two trees; keying by `KeyActiveInfo.key()` (reading the old
   key as a fallback) would make it future-proof.
4. **The static mixin bridges** (`BreakSpeedBoosts`, `BlockXpBoosts`, `DurabilitySavers`,
   `CritPerks`, `Archaeologist`) are a necessary compromise with mixins and are now documented as
   such. `CritPerks`' streak map outlives a singleplayer world; harmless but could be cleared on
   server stop.
5. **In-game tests.** Wiring that depends on event order (Smelter's Touch → Yield → Sawmill →
   Lucky Strike) has no automated test. A few Fabric gametests would lock it in.
6. Minor: the empty `skillcraft.client.mixins.json` could be removed until it's needed; the
   composition root still uses wildcard imports; `build.gradle` still carries template comments.

## In-game smoke test before release

- Each V perk (Detonate, Hurl, Ground Pound, Whirlwind): fires, shows its cooldown, a press with
  no target costs nothing, and the cooldown survives a relog.
- Tunnel Bore and Wide Dig break 3×3 during their ability; Ore Sense and Dowsing outlines appear
  and clear.
- Smelter's Touch ingots are copied by Yield; Sawmill turns Yield's extra logs into planks;
  Lucky Strike still drops its bonus.
- Skills screen: Overview tab text and numbers, tree tooltips for a locked node, respec message
  with the refunded points.
- Keys R, V, ~ and K; `/skillcraft reload` after editing `config/skillcraft.json`.
