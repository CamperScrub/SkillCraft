package com.camperscrub.skillcraft.config;

import com.camperscrub.skillcraft.SkillCraft;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Holds the config every class reads, and loads and saves {@code config/skillcraft.json}.
 *
 * <p>Until something loads it, {@link #get()} returns the defaults, so tests and the client's
 * main menu always have values. The server loads the file on start and on reload; clients swap
 * in the server's copy when it arrives ({@link #apply}) and go back to their own on leaving.
 */
public final class Config {

    private static final Logger LOGGER = LoggerFactory.getLogger(SkillCraft.MOD_ID);
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    private static volatile SkillCraftConfig current = new SkillCraftConfig();
    /** Bumped on every change, so anything built from the config (the XP curve) knows to rebuild. */
    private static volatile int version;

    private Config() {
    }

    public static SkillCraftConfig get() {
        return current;
    }

    public static int version() {
        return version;
    }

    public static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve(SkillCraft.MOD_ID + ".json");
    }

    /**
     * Reads the config file, falling back to the defaults for anything missing, then writes it
     * back so every option appears in it. A broken file is reported and left alone; the defaults
     * are used until it's fixed.
     *
     * @return null if it loaded, otherwise what went wrong
     */
    public static String load() {
        Path file = file();
        SkillCraftConfig loaded = new SkillCraftConfig();
        String problem = null;
        if (Files.exists(file)) {
            try {
                loaded = parse(Files.readString(file));
            } catch (IOException | JsonParseException | IllegalArgumentException e) {
                problem = e.getMessage();
                LOGGER.error("Couldn't read {}, using the defaults until it's fixed: {}", file, problem);
                loaded = new SkillCraftConfig();
            }
        }
        set(loaded);
        if (problem == null) {
            try {
                Files.createDirectories(file.getParent());
                Files.writeString(file, toJson(loaded));
            } catch (IOException e) {
                LOGGER.warn("Couldn't write {}: {}", file, e.getMessage());
            }
        }
        return problem;
    }

    /** Uses the server's config, as sent to this client. */
    public static void apply(String json) {
        try {
            set(parse(json));
        } catch (JsonParseException | IllegalArgumentException e) {
            LOGGER.error("The server sent a config this client couldn't read: {}", e.getMessage());
        }
    }

    /** Back to the defaults, for example after leaving a server. */
    public static void reset() {
        set(new SkillCraftConfig());
    }

    public static String toJson(SkillCraftConfig config) {
        return GSON.toJson(config);
    }

    /** Reads a config, keeping the default for every field the JSON leaves out, and checks it. */
    public static SkillCraftConfig parse(String json) {
        SkillCraftConfig parsed = GSON.fromJson(json, SkillCraftConfig.class);
        if (parsed == null) {
            parsed = new SkillCraftConfig();
        }
        ConfigChecks.fill(parsed);
        ConfigChecks.check(parsed);
        return parsed;
    }

    private static void set(SkillCraftConfig config) {
        current = config;
        version++;
    }
}
