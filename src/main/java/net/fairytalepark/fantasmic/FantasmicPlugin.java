package net.fairytalepark.fantasmic;

import org.bukkit.plugin.java.JavaPlugin;

public class FantasmicPlugin extends JavaPlugin {

    private static FantasmicPlugin instance;
    private ShowManager showManager;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        showManager = new ShowManager(this);

        getServer().getPluginManager().registerEvents(new PlayerListener(this), this);
        getCommand("fantasmicshow").setExecutor(new FantasmicCommand(this));

        getLogger().info("Fantasmic Theater plugin enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("Fantasmic Theater plugin disabled!");
    }

    public static FantasmicPlugin getInstance() {
        return instance;
    }

    public ShowManager getShowManager() {
        return showManager;
    }
}
