package org.conquestClans.conquestclans;

import org.bukkit.plugin.java.JavaPlugin;
import org.conquestClans.conquestclans.configurationHandler.ConfigurationManager;

public final class ConquestClans extends JavaPlugin {

    private static ConquestClans pluginInstance;
    private ConfigurationManager configurationManager;

    @Override
    public void onEnable() {
        // Plugin startup logic

    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }

    public static ConquestClans getInstance() {
        return pluginInstance;
    }

    public ConfigurationManager getConfigurationManager() {
        return configurationManager;
    }
}
