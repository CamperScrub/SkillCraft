package com.camperscrub.skillcraft.perk;

import java.util.function.ToIntFunction;
import com.camperscrub.skillcraft.config.SkillCraftConfig;
import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.ability.AbilityTimings;
import com.camperscrub.skillcraft.skill.Skill;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

import java.util.List;
import java.util.Optional;

/**
 * What the client needs to show a key active on the HUD and the skills screen: its node, the
 * tool that uses it and its cooldown. Shared by both sides, so they always agree.
 *
 * @param skill         the skill whose tree it's in
 * @param node          its node id, for its name ({@code tree.skillcraft.<skill>.<node>})
 * @param tools         the tools that use it
 * @param cooldownTicks how long it rests after a use
 */
public record KeyActiveInfo(Skill skill, String node, TagKey<Item> tools, ToIntFunction<SkillCraftConfig> cooldownSeconds) {

    public static final KeyActiveInfo DETONATE = new KeyActiveInfo(Skill.MINING, "detonate", ItemTags.PICKAXES,
            config -> config.mining.detonateCooldownSeconds);
    public static final KeyActiveInfo HURL = new KeyActiveInfo(Skill.WOODCUTTING, "hurl", ItemTags.AXES,
            config -> config.woodcutting.hurlCooldownSeconds);
    public static final KeyActiveInfo GROUND_POUND = new KeyActiveInfo(Skill.EXCAVATION, "ground_pound",
            ItemTags.SHOVELS, config -> config.excavation.groundPoundCooldownSeconds);
    public static final KeyActiveInfo WHIRLWIND = new KeyActiveInfo(Skill.SWORDSMANSHIP, "whirlwind", ItemTags.SWORDS,
            config -> config.swordsmanship.whirlwindCooldownSeconds);

    public static final List<KeyActiveInfo> ALL = List.of(DETONATE, HURL, GROUND_POUND, WHIRLWIND);

    /** "mining:detonate", how the server and client name it to each other. */
    public String key() {
        return skill.id() + ":" + node;
    }

    public static Optional<KeyActiveInfo> byKey(String key) {
        return ALL.stream().filter(info -> info.key().equals(key)).findFirst();
    }

    /** The key active of a skill's tree. */
    public static KeyActiveInfo of(Skill skill) {
        return ALL.stream().filter(info -> info.skill() == skill).findFirst().orElseThrow();
    }

    /** The cooldown in ticks, from the config. */
    public long cooldownTicks() {
        return (long) cooldownSeconds.applyAsInt(Config.get()) * AbilityTimings.TICKS_PER_SECOND;
    }
}
