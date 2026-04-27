package net.fairytalepark.fantasmic;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

import static net.fairytalepark.fantasmic.ShowManager.color;

public class PlayerListener implements Listener {

    private final FantasmicPlugin plugin;

    public PlayerListener(FantasmicPlugin plugin) {
        this.plugin = plugin;
    }

    private ItemStack getShowItem() {
        ItemStack item = new ItemStack(Material.NETHER_STAR);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(color("&d&lFantasmic!"));
        meta.setLore(List.of(color("&7Right-click to open the show menu")));
        item.setItemMeta(meta);
        return item;
    }

    private boolean isShowItem(ItemStack item) {
        if (item == null || item.getType() != Material.NETHER_STAR) return false;
        if (!item.hasItemMeta()) return false;
        return color("&d&lFantasmic!").equals(item.getItemMeta().getDisplayName());
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        ShowManager sm = plugin.getShowManager();

        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            // Teleport to spawn
            if (sm.getSpawn() != null) {
                if (player.hasPermission("fantasmic.bypass.spawn")) {
                    player.sendMessage(color("  &7&oSpawn bypass active."));
                } else {
                    player.teleport(sm.getSpawn());
                }
            }

            // Give item in slot 4
            player.getInventory().setItem(4, getShowItem());

            // Welcome message
            player.sendMessage("");
            player.sendMessage(color("&5&m                                        "));
            player.sendMessage("");
            player.sendMessage(color("  &d&l✦ &f&lWelcome to &d&lFantasmic Theater&f&l! &d&l✦"));
            player.sendMessage("");
            player.sendMessage(color("  &7We hope you enjoy the magic of the show."));
            player.sendMessage(color("  &7Server&f: &bshow-fantasmic-01"));
            player.sendMessage(color("  &7Status&f:  " + sm.getStatusColor() + sm.getStatus()));
            player.sendMessage("");
            player.sendMessage(color("  &7Right-click your &d&lFantasmic! &7item to open the show menu."));
            player.sendMessage("");
            player.sendMessage(color("&5&m                                        "));
            player.sendMessage("");
        }, 2L);
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        ShowManager sm = plugin.getShowManager();

        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            if (sm.getSpawn() != null && !player.hasPermission("fantasmic.bypass.spawn")) {
                player.teleport(sm.getSpawn());
            }
            player.getInventory().setItem(4, getShowItem());
        }, 2L);
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        event.getDrops().removeIf(this::isShowItem);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        if (isShowItem(event.getCurrentItem()) || isShowItem(event.getCursor())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent event) {
        if (isShowItem(event.getItemDrop().getItemStack())) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(color("  &7You cannot drop the &d&lFantasmic! &7item."));
        }
    }
}
