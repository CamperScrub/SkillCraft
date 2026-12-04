package com.camperscrub.skillcraft.perk;

import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.config.SkillCraftConfig;
import com.camperscrub.skillcraft.skill.NodeRef;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.skill.excavation.ExcavationNodes;
import com.camperscrub.skillcraft.skill.mining.MiningNodes;
import com.camperscrub.skillcraft.skill.swordsmanship.SwordsmanshipNodes;
import com.camperscrub.skillcraft.skill.woodcutting.WoodcuttingNodes;
import com.camperscrub.skillcraft.util.Ticks;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

import java.util.List;
import java.util.Optional;
import java.util.function.ToIntFunction;

/**
 * What the client needs to show a key active on the HUD and the skills screen: its node, the
 * tool that uses it and its cooldown. Shared by both sides, so they always agree.
 *
 * @param node          its node, which names it on screen
 * @param tools         the tools that use it
 * @param cooldownSeconds how long it rests after a use, read from the config
 */
public record KeyActiveInfo(NodeRef node, TagKey<Item> tools, ToIntFunction<SkillCraftConfig> cooldownSeconds) {

    public static final KeyActiveInfo DETONATE = new KeyActiveInfo(MiningNodes.DETONATE, ItemTags.PICKAXES,
            config -> config.mining.detonateCooldownSeconds);
    public static final KeyActiveInfo HURL = new KeyActiveInfo(WoodcuttingNodes.HURL, ItemTags.AXES,
            config -> config.woodcutting.hurlCooldownSeconds);
    public static final KeyActiveInfo GROUND_POUND = new KeyActiveInfo(ExcavationNodes.GROUND_POUND, ItemTags.SHOVELS,
            config -> config.excavation.groundPoundCooldownSeconds);
    public static final KeyActiveInfo WHIRLWIND = new KeyActiveInfo(SwordsmanshipNodes.WHIRLWIND, ItemTags.SWORDS,
            config -> config.swordsmanship.whirlwindCooldownSeconds);

    public static final List<KeyActiveInfo> ALL = List.of(DETONATE, HURL, GROUND_POUND, WHIRLWIND);

    /** The skill whose tree it's in. */
    public Skill skill() {
        return node.skill();
    }

    /** "mining:detonate", how the server and client name it to each other. */
    public String key() {
        return node.key();
    }

    public static Optional<KeyActiveInfo> byKey(String key) {
        return ALL.stream().filter(info -> info.key().equals(key)).findFirst();
    }

    /** The key active of a skill's tree, if it has one (Herbalism has none). */
    public static Optional<KeyActiveInfo> of(Skill skill) {
        return ALL.stream().filter(info -> info.skill() == skill).findFirst();
    }

    /** The cooldown in ticks, from the config. */
    public long cooldownTicks() {
        return Ticks.ofSeconds(cooldownSeconds.applyAsInt(Config.get()));
    }
}
