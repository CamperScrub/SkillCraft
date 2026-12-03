# SkillCraft

A Fabric mod for Minecraft 26.3 that adds RuneScape-style skills — **Mining**, **Woodcutting**,
**Excavation** and **Swordsmanship** — each levelling from 0 to 1000, with passives that grow with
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

## License

CC0-1.0, see `LICENSE`.
