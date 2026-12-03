# Changelog

## 1.0.0 — unreleased

First release, for Minecraft 26.3 (Fabric).

- Four skills, each levelling to 1000: Mining, Woodcutting, Excavation and Swordsmanship.
- Passive bonuses that grow with level, a super ability per skill (readied with R), and a V-key
  active perk per skill tree.
- A skill tree per skill with three branches, either/or choices and four capstones unlocked at
  levels 250, 500, 750 and 1000. Respec costs vanilla experience (free in creative).
- Placed blocks give no XP or bonus drops, and fake players from automation mods (such as Create's
  Deployer) earn no XP and get no perks.
- Everything tunable in `config/skillcraft.json`, synced to players and reloadable with
  `/skillcraft reload`. Values are range-checked on load.
- Players whose SkillCraft doesn't match the server's are told which versions differ instead of
  hitting errors later.
