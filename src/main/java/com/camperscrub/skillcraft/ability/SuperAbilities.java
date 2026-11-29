package com.camperscrub.skillcraft.ability;

import com.camperscrub.skillcraft.skill.excavation.GigaDrillBreaker;
import com.camperscrub.skillcraft.skill.mining.SuperBreaker;
import com.camperscrub.skillcraft.skill.swordsmanship.SerratedStrikes;
import com.camperscrub.skillcraft.skill.woodcutting.LumberFrenzy;

import java.util.List;

/**
 * Every super ability, shared by the server and client so both always have the same list.
 * Abilities hold no state (timers live in {@link AbilityService}), so one instance of each is
 * safe to share.
 */
public final class SuperAbilities {

    public static final SuperBreaker SUPER_BREAKER = new SuperBreaker();
    public static final LumberFrenzy LUMBER_FRENZY = new LumberFrenzy();
    public static final GigaDrillBreaker GIGA_DRILL_BREAKER = new GigaDrillBreaker();
    public static final SerratedStrikes SERRATED_STRIKES = new SerratedStrikes();

    public static final List<SuperAbility> ALL =
            List.of(SUPER_BREAKER, LUMBER_FRENZY, GIGA_DRILL_BREAKER, SERRATED_STRIKES);

    private SuperAbilities() {
    }
}