package org.conquestpearls.conquestPearls;

import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;
import org.conquestpearls.conquestPearls.commandHandler.CommandManager;
import org.conquestpearls.conquestPearls.configurationHandler.ConfigurationManager;

import java.util.List;

/**
 * 🧱 ConquestPearls
 * Main plugin class. Handles lifecycle, configuration, and listener registration.
 */
public final class ConquestPearls extends JavaPlugin {

    private static ConquestPearls instance;
    private ConfigurationManager configurationManager;

    @Override
    public void onEnable() {
        instance = this;
        getLogger().info("🔧  Initializing ConquestPearls...");

        // 🔁 Load config and YAML files
        configurationManager = new ConfigurationManager();
        configurationManager.initialize();

        // 📜 Register commands
        setupCommands();

        // 🎧 Register events
        registerListeners();

        getLogger().info("✅  ConquestPearls enabled successfully.");
    }

    @Override
    public void onDisable() {
        getLogger().info("📴  ConquestPearls has been disabled.");
    }

    /**
     * Reloads configuration and supporting files.
     */
    public void reload() {
        getLogger().info("🔄  Reloading ConquestPearls...");
        configurationManager.initialize();
        getLogger().info("✅  Reload complete.");
    }

    /**
     * Registers main command and aliases as defined in plugin.yml and config.yml
     */
    private void setupCommands() {
        CommandManager commandManager = new CommandManager();

        // Main command must match plugin.yml
        PluginCommand baseCommand = getCommand("conquestpearls");
        if (baseCommand == null) {
            getLogger().severe("❌  Command 'conquestpearls' not registered in plugin.yml.");
            return;
        }

        baseCommand.setExecutor(commandManager);
        baseCommand.setTabCompleter(commandManager);

        // Log aliases defined in config (not dynamically registered but good for debugging)
        List<String> aliases = getConfig().getStringList("command-aliases");
        if (!aliases.isEmpty()) {
            getLogger().info("🔗  Registered aliases from config: " + String.join(", ", aliases));
        }
    }

    /**
     * Registers all Bukkit event listeners.
     */
    private void registerListeners() {
        // Bukkit.getPluginManager().registerEvents(new ExampleListener(), this);
    }

    public static ConquestPearls getInstance() {
        return instance;
    }

    public ConfigurationManager getConfigurationManager() {
        return configurationManager;
    }
}
