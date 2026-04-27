package net.fairytalepark.fantasmic;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.configuration.file.FileConfiguration;

public class ShowManager {

    private final FantasmicPlugin plugin;
    private String status;
    private String statusColor;
    private Location spawn;

    public ShowManager(FantasmicPlugin plugin) {
        this.plugin = plugin;
        load();
    }

    public void load() {
        FileConfiguration config = plugin.getConfig();
        this.status = config.getString("show.status", "Coming Soon");
        this.statusColor = config.getString("show.status-color", "&e");

        if (config.contains("show.spawn")) {
            this.spawn = (Location) config.get("show.spawn");
        }
    }

    public void save() {
        plugin.getConfig().set("show.status", status);
        plugin.getConfig().set("show.status-color", statusColor);
        if (spawn != null) {
            plugin.getConfig().set("show.spawn", spawn);
        } else {
            plugin.getConfig().set("show.spawn", null);
        }
        plugin.saveConfig();
    }

    public void setStatus(String status, String color) {
        this.status = status;
        this.statusColor = color;
        save();

        String bar = "&5&m                                        ";
        String title = "  &d&l✦ &f&lFantasmic Theater &d&l✦";

        Bukkit.broadcastMessage(color(bar));
        Bukkit.broadcastMessage(color(title));

        switch (status) {
            case "Live" ->
                Bukkit.broadcastMessage(color("  &7The show is now &a&lLive&7! Enjoy the magic. &d✨"));
            case "Coming Soon" ->
                Bukkit.broadcastMessage(color("  &7The show is &e&lComing Soon&7! Stay tuned. &d✨"));
            case "Intermission" ->
                Bukkit.broadcastMessage(color("  &7The show is on &b&lIntermission&7. Back shortly! &d✨"));
            case "Closed" ->
                Bukkit.broadcastMessage(color("  &7The show is now &c&lClosed&7. See you next time! &d✨"));
        }

        Bukkit.broadcastMessage(color(bar));
    }

    public String getStatus() { return status; }
    public String getStatusColor() { return statusColor; }
    public Location getSpawn() { return spawn; }

    public void setSpawn(Location loc) {
        this.spawn = loc;
        save();
    }

    public void deleteSpawn() {
        this.spawn = null;
        save();
    }

    public static String color(String msg) {
        return ChatColor.translateAlternateColorCodes('&', msg);
    }
}
