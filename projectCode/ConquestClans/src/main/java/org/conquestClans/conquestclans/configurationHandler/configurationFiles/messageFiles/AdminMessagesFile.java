package org.conquestClans.conquestclans.configurationHandler.configurationFiles.messageFiles;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.conquestClans.conquestclans.ConquestClans;

import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

/**
 * 💬 AdminMessagesFile
 * Static loader/holder for adminMessages.yml
 * - Copies defaults from resources/messagesConfiguration/adminMessages.yml
 * - Saves/loads at /plugins/ConquestClans/adminMessages.yml
 */
public final class AdminMessagesFile {

    private static final ConquestClans plugin = ConquestClans.getInstance();
    private static final Logger log = plugin.getLogger();

    // Single source-of-truth path for the JAR resource
    private static final String RESOURCE_PATH = "messagesConfiguration/adminMessages.yml";

    private static YamlConfiguration yaml;
    private static File file;

    private AdminMessagesFile() {}

    public static void load() {
        try {
            File dataFolder = plugin.getDataFolder();
            if (!dataFolder.exists() && !dataFolder.mkdirs()) {
                log.warning("⚠️ Failed to create plugin data folder: " + dataFolder.getAbsolutePath());
            }

            file = new File(dataFolder, "adminMessages.yml");

            if (!file.exists()) {
                try (InputStream in = plugin.getResource(RESOURCE_PATH)) {
                    if (in != null) {
                        Files.copy(in, file.toPath());
                        log.info("📄 Created default adminMessages.yml");
                    } else {
                        log.warning("⚠️ Missing embedded resource: " + RESOURCE_PATH);
                        if (file.createNewFile()) {
                            log.warning("ℹ️ Created empty adminMessages.yml (no defaults found).");
                        }
                    }
                }
            }

            yaml = YamlConfiguration.loadConfiguration(file);

            // Wire defaults from JAR (if present)
            try (InputStream defStream = plugin.getResource(RESOURCE_PATH)) {
                if (defStream != null) {
                    YamlConfiguration def = YamlConfiguration.loadConfiguration(
                            new InputStreamReader(defStream, StandardCharsets.UTF_8));
                    yaml.setDefaults(def);
                    yaml.options().copyDefaults(true);
                }
            }

            log.info("✅ Loaded adminMessages.yml successfully.");
        } catch (Exception e) {
            log.severe("❌ Failed to load adminMessages.yml: " + e.getMessage());
        }
    }

    public static void reload() {
        if (file == null) { load(); return; }
        yaml = YamlConfiguration.loadConfiguration(file);
        try (InputStream defStream = plugin.getResource(RESOURCE_PATH)) {
            if (defStream != null) {
                YamlConfiguration def = YamlConfiguration.loadConfiguration(
                        new InputStreamReader(defStream, StandardCharsets.UTF_8));
                yaml.setDefaults(def);
                yaml.options().copyDefaults(true);
            }
        } catch (Exception ignored) {}
        log.info("🔁 Reloaded adminMessages.yml.");
    }

    public static void save() {
        if (yaml == null || file == null) return;
        try {
            yaml.save(file);
            log.info("💾 Saved adminMessages.yml.");
        } catch (Exception e) {
            log.severe("❌ Failed to save adminMessages.yml: " + e.getMessage());
        }
    }

    // -------- Accessors --------
    public static YamlConfiguration get() { return yaml; }

    public static boolean contains(String path) { return yaml != null && yaml.contains(path); }

    public static String getString(String path, String def) { return yaml != null ? yaml.getString(path, def) : def; }

    public static List<String> getStringList(String path) { return yaml != null ? yaml.getStringList(path) : Collections.emptyList(); }

    public static ConfigurationSection getSection(String path) { return yaml != null ? yaml.getConfigurationSection(path) : null; }
}
