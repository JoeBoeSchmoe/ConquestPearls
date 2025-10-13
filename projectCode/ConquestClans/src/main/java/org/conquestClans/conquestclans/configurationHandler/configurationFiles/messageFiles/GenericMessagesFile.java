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
 * 💬 GenericMessagesFile
 * Loads and manages genericMessages.yml
 * Looks for the file inside resources/messagesConfiguration/
 * but saves it directly in the plugin's data folder.
 */
public final class GenericMessagesFile {

    private static final ConquestClans plugin = ConquestClans.getInstance();
    private static final Logger log = plugin.getLogger();

    private static final String RESOURCE_PATH = "messagesConfiguration/genericMessages.yml"; // 👈 only one constant

    private static YamlConfiguration yaml;
    private static File file;

    private GenericMessagesFile() {}

    public static void load() {
        try {
            File dataFolder = plugin.getDataFolder();
            if (!dataFolder.exists() && !dataFolder.mkdirs()) {
                log.warning("⚠️ Failed to create plugin data folder: " + dataFolder.getAbsolutePath());
            }

            file = new File(dataFolder, "genericMessages.yml");

            if (!file.exists()) {
                try (InputStream in = plugin.getResource(RESOURCE_PATH)) {
                    if (in != null) {
                        Files.copy(in, file.toPath());
                        log.info("📄 Created default genericMessages.yml");
                    } else {
                        log.warning("⚠️ Missing embedded resource: " + RESOURCE_PATH);
                        if (file.createNewFile()) {
                            log.warning("ℹ️ Created empty genericMessages.yml (no defaults found).");
                        }
                    }
                }
            }

            yaml = YamlConfiguration.loadConfiguration(file);

            // Load defaults from JAR
            try (InputStream defStream = plugin.getResource(RESOURCE_PATH)) {
                if (defStream != null) {
                    YamlConfiguration def = YamlConfiguration.loadConfiguration(
                            new InputStreamReader(defStream, StandardCharsets.UTF_8));
                    yaml.setDefaults(def);
                    yaml.options().copyDefaults(true);
                }
            }

            log.info("✅ Loaded genericMessages.yml successfully.");
        } catch (Exception e) {
            log.severe("❌ Failed to load genericMessages.yml: " + e.getMessage());
        }
    }

    public static void reload() {
        if (file == null) {
            load();
            return;
        }
        yaml = YamlConfiguration.loadConfiguration(file);
        try (InputStream defStream = plugin.getResource(RESOURCE_PATH)) {
            if (defStream != null) {
                YamlConfiguration def = YamlConfiguration.loadConfiguration(
                        new InputStreamReader(defStream, StandardCharsets.UTF_8));
                yaml.setDefaults(def);
                yaml.options().copyDefaults(true);
            }
        } catch (Exception ignored) {}
        log.info("🔁 Reloaded genericMessages.yml.");
    }

    public static void save() {
        if (yaml == null || file == null) return;
        try {
            yaml.save(file);
            log.info("💾 Saved genericMessages.yml.");
        } catch (Exception e) {
            log.severe("❌ Failed to save genericMessages.yml: " + e.getMessage());
        }
    }

    public static YamlConfiguration get() { return yaml; }

    public static boolean contains(String path) {
        return yaml != null && yaml.contains(path);
    }

    public static String getString(String path, String def) {
        return yaml != null ? yaml.getString(path, def) : def;
    }

    public static List<String> getStringList(String path) {
        return yaml != null ? yaml.getStringList(path) : Collections.emptyList();
    }

    public static ConfigurationSection getSection(String path) {
        return yaml != null ? yaml.getConfigurationSection(path) : null;
    }
}
