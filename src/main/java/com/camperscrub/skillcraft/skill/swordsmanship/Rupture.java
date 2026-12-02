package com.camperscrub.skillcraft.skill.swordsmanship;

import com.camperscrub.skillcraft.config.Config;
/**
 * Rupture numbers. Pure logic: no Minecraft classes.
 *
 * <p>Sword hits have a chance to make the target bleed for 5 seconds, one tick of damage every
 * half second (10 ticks in all). Unlike the other passives, the chance and damage grow a little
 * with every level instead of in steps:
 * <pre>
 *   level                  0      250    500    750    1000
 *   chance on hit          10%    20%    30%    40%    50%
 *   damage per tick, mob   0.5    0.625  0.75   0.875  1.0
 *   damage per tick, PvP   0.1    0.15   0.2    0.25   0.3
 * </pre>
 */
public final class Rupture {

    /** How long a bleed lasts, in game ticks (5 seconds). */
    public static final int DURATION_TICKS = 100;

    /** Game ticks between bleed ticks (half a second). */
    public static final int TICK_INTERVAL = 10;

    private Rupture() {
    }

    /** The chance (0 to 1) a sword hit causes a bleed: 10% at level 0, plus 0.04% per level. */
    public static double chance(int level) {
        return Config.get().passives.ruptureChanceBase + Config.get().passives.ruptureChancePerLevel * level;
    }

    /** Damage per bleed tick against mobs: 0.5 at level 0, plus 0.0005 per level. */
    public static double mobTickDamage(int level) {
        return Config.get().passives.ruptureMobDamageBase + Config.get().passives.ruptureMobDamagePerLevel * level;
    }

    /** Damage per bleed tick against players: 0.1 at level 0, plus 0.0002 per level (0.3 at 1000). */
    public static double playerTickDamage(int level) {
        return Config.get().passives.rupturePlayerDamageBase + Config.get().passives.rupturePlayerDamagePerLevel * level;
    }
}