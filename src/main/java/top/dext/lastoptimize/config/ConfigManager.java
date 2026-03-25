package top.dext.lastoptimize.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;
import top.dext.lastoptimize.LastOptimizeMod;

public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("lastoptimize.json");
    private static LastOptimizeConfig config = new LastOptimizeConfig();
    private static long lastModified = Long.MIN_VALUE;

    private ConfigManager() {
    }

    public static synchronized void load() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            if (!Files.exists(CONFIG_PATH)) {
                save();
                return;
            }

            String json = Files.readString(CONFIG_PATH, StandardCharsets.UTF_8);
            LastOptimizeConfig loaded = GSON.fromJson(json, LastOptimizeConfig.class);
            config = loaded == null ? new LastOptimizeConfig() : loaded;
            if (config.tier == null) {
                config.tier = OptimizationTier.LITE;
            }
            lastModified = Files.getLastModifiedTime(CONFIG_PATH).toMillis();
        } catch (IOException exception) {
            LastOptimizeMod.LOGGER.warn("Failed to load config, falling back to defaults", exception);
            config = new LastOptimizeConfig();
        }
    }

    public static synchronized void reloadIfChanged() {
        try {
            if (!Files.exists(CONFIG_PATH)) {
                return;
            }

            long currentLastModified = Files.getLastModifiedTime(CONFIG_PATH).toMillis();
            if (currentLastModified != lastModified) {
                load();
            }
        } catch (IOException exception) {
            LastOptimizeMod.LOGGER.warn("Failed to refresh config timestamp", exception);
        }
    }

    public static synchronized void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(config), StandardCharsets.UTF_8);
            lastModified = Files.getLastModifiedTime(CONFIG_PATH).toMillis();
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to save " + CONFIG_PATH, exception);
        }
    }

    public static synchronized OptimizationTier getTier() {
        return config.tier;
    }

    public static synchronized void setTier(OptimizationTier tier) {
        config.tier = tier;
        save();
    }

    public static synchronized boolean isHudEnabled() {
        return config.hudEnabled;
    }

    public static synchronized void setHudEnabled(boolean enabled) {
        config.hudEnabled = enabled;
        save();
    }

    public static Path getConfigPath() {
        return CONFIG_PATH;
    }
}
