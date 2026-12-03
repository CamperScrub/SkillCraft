package com.camperscrub.skillcraft.data;

import com.camperscrub.skillcraft.SkillCraft;
import com.camperscrub.skillcraft.skill.Skill;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

/**
 * Every piece of data SkillCraft stores on players, chunks and mobs, with how it's saved and how
 * (if at all) it's synced to the client. Ids are saved in worlds, so never rename one.
 */
public final class SkillAttachments {

    private SkillAttachments() {
    }

    // --- Save format: readable and robust, keyed by skill id ---

    private static final Codec<Skill> SKILL_CODEC = idCodec(Skill::byId, Skill::id, "skill id");

    private static final Codec<PlayerSkills> SAVE_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.unboundedMap(SKILL_CODEC, Codec.LONG)
                    .optionalFieldOf("xp", Map.of())
                    .forGetter(PlayerSkills::totalXp)
    ).apply(instance, PlayerSkills::new));

    // --- Network format: compact, one number per skill in enum order ---

    private static final StreamCodec<ByteBuf, PlayerSkills> SYNC_CODEC =
            ByteBufCodecs.VAR_LONG.apply(ByteBufCodecs.list())
                    .map(values -> new PlayerSkills(bySkillOrder(values)), skills -> inSkillOrder(skills::xp));

    // --- The attachment itself (must come AFTER the codecs; see below) ---

    public static final AttachmentType<PlayerSkills> PLAYER_SKILLS = AttachmentRegistry.create(
            SkillCraft.id("player_skills"),
            builder -> builder
                    .initializer(() -> PlayerSkills.EMPTY)
                    .persistent(SAVE_CODEC)
                    .copyOnDeath()
                    .syncWith(SYNC_CODEC, AttachmentSyncPredicate.targetOnly()));

    // --- Skill trees: node id → rank, per skill ---

    private static final Codec<PlayerTrees> TREES_SAVE_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.unboundedMap(SKILL_CODEC, Codec.unboundedMap(Codec.STRING, Codec.INT))
                    .optionalFieldOf("ranks", Map.of())
                    .forGetter(PlayerTrees::ranks)
    ).apply(instance, PlayerTrees::new));

    /** One node id → rank map per skill, in enum order. */
    private static final StreamCodec<ByteBuf, PlayerTrees> TREES_SYNC_CODEC =
            ByteBufCodecs.<ByteBuf, String, Integer, Map<String, Integer>>map(HashMap::new,
                            ByteBufCodecs.STRING_UTF8, ByteBufCodecs.VAR_INT)
                    .apply(ByteBufCodecs.list())
                    .map(values -> new PlayerTrees(bySkillOrder(values)), trees -> inSkillOrder(trees::ranks));

    public static final AttachmentType<PlayerTrees> PLAYER_TREES = AttachmentRegistry.create(
            SkillCraft.id("player_trees"),
            builder -> builder
                    .initializer(() -> PlayerTrees.EMPTY)
                    .persistent(TREES_SAVE_CODEC)
                    .copyOnDeath()
                    .syncWith(TREES_SYNC_CODEC, AttachmentSyncPredicate.targetOnly()));

    // --- Switchable perks that are turned off ---

    private static final Codec<PerkToggles> TOGGLES_SAVE_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.listOf()
                    .optionalFieldOf("off", List.of())
                    .forGetter(toggles -> List.copyOf(toggles.off()))
    ).apply(instance, off -> new PerkToggles(Set.copyOf(off))));

    private static final StreamCodec<ByteBuf, PerkToggles> TOGGLES_SYNC_CODEC =
            ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list())
                    .map(off -> new PerkToggles(Set.copyOf(off)), toggles -> List.copyOf(toggles.off()));

    public static final AttachmentType<PerkToggles> PERK_TOGGLES = AttachmentRegistry.create(
            SkillCraft.id("perk_toggles"),
            builder -> builder
                    .initializer(() -> PerkToggles.EMPTY)
                    .persistent(TOGGLES_SAVE_CODEC)
                    .copyOnDeath()
                    .syncWith(TOGGLES_SYNC_CODEC, AttachmentSyncPredicate.targetOnly()));

    // --- Placed blocks (per chunk, server only) ---

    private static final Codec<PlacedBlocks> PLACED_BLOCKS_CODEC = Codec.LONG.listOf().xmap(
            list -> new PlacedBlocks(Set.copyOf(list)),
            placed -> List.copyOf(placed.positions()));

    public static final AttachmentType<PlacedBlocks> PLACED_BLOCKS = AttachmentRegistry.create(
            SkillCraft.id("placed_blocks"),
            builder -> builder.persistent(PLACED_BLOCKS_CODEC));

    // --- Spawn origin (per mob, server only) ---

    private static final Codec<SpawnOrigin> SPAWN_ORIGIN_CODEC = idCodec(SpawnOrigin::byId, SpawnOrigin::id,
            "spawn origin");

    public static final AttachmentType<SpawnOrigin> SPAWN_ORIGIN = AttachmentRegistry.create(
            SkillCraft.id("spawn_origin"),
            builder -> builder
                    .persistent(SPAWN_ORIGIN_CODEC)
                    .copyOnDeath()); // on mobs, this also covers conversions like zombie → drowned

    // --- Super ability and key active cooldowns, saved as ticks left when a player leaves ---

    /** See {@link SavedCooldowns} for the format. Server only. */
    public static final AttachmentType<Map<String, List<Long>>> SAVED_COOLDOWNS = AttachmentRegistry.create(
            SkillCraft.id("saved_cooldowns"),
            builder -> builder.persistent(Codec.unboundedMap(Codec.STRING, Codec.LONG.listOf())));

    /**
     * Call once from onInitialize: loading this class registers every attachment above at startup,
     * before any world loads.
     */
    public static void init() {
        // Nothing to do: the static fields above register themselves when the class loads.
    }

    /** A codec that saves a value as its string id and reports an unknown id as an error. */
    private static <T> Codec<T> idCodec(Function<String, Optional<T>> byId, Function<T, String> id, String what) {
        return Codec.STRING.comapFlatMap(
                key -> byId.apply(key)
                        .map(DataResult::success)
                        .orElseGet(() -> DataResult.error(() -> "Unknown " + what + ": " + key)),
                id);
    }

    /** One value per skill, in enum order, for the compact sync format. */
    private static <T> List<T> inSkillOrder(Function<Skill, T> value) {
        return Arrays.stream(Skill.values()).map(value).toList();
    }

    /** The reverse of {@link #inSkillOrder}. Extra values (from a newer version) are ignored. */
    private static <T> Map<Skill, T> bySkillOrder(List<T> values) {
        Skill[] skills = Skill.values();
        Map<Skill, T> map = new EnumMap<>(Skill.class);
        for (int i = 0; i < Math.min(skills.length, values.size()); i++) {
            map.put(skills[i], values.get(i));
        }
        return map;
    }
}
