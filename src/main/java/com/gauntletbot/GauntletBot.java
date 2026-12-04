package com.gauntletbot;

import org.bukkit.plugin.java.JavaPlugin;

public final class GauntletBot extends JavaPlugin {

    private LanguageManager languageManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        languageManager = new LanguageManager(this);
        languageManager.load();

        var gauntlet = getCommand("gauntlet");
        if (gauntlet == null) {
            getLogger().severe("Command 'gauntlet' is missing from plugin.yml. Disabling.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        GauntletCommand handler = new GauntletCommand(this);
        gauntlet.setExecutor(handler);
        gauntlet.setTabCompleter(handler);

        getLogger().info("GauntletBot enabled.");
    }

    @Override
    public void onDisable() {
        if (languageManager != null) {
            languageManager.save();
        }
        getLogger().info("GauntletBot disabled.");
    }

    public LanguageManager getLanguageManager() {
        return languageManager;
    }
}
