package net.fairytalepark.fantasmic;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import static net.fairytalepark.fantasmic.ShowManager.color;

public class FantasmicCommand implements CommandExecutor {

    private final FantasmicPlugin plugin;

    public FantasmicCommand(FantasmicPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {

        if (!sender.hasPermission("fantasmic.admin")) {
            sender.sendMessage(color("&cYou do not have permission to use this command."));
            return true;
        }

        ShowManager sm = plugin.getShowManager();

        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        switch (args[0].toLowerCase()) {

            case "setspawn" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage(color("&cOnly players can use this command."));
                    return true;
                }
                sm.setSpawn(player.getLocation());
                player.sendMessage(color("  &7Theater spawn set successfully."));
            }

            case "delspawn" -> {
                sm.deleteSpawn();
                sender.sendMessage(color("  &7Theater spawn has been &cremoved&7."));
            }

            case "spawn" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage(color("&cOnly players can use this command."));
                    return true;
                }
                if (sm.getSpawn() != null) {
                    player.teleport(sm.getSpawn());
                    player.sendMessage(color("  &7Teleported to theater spawn."));
                } else {
                    player.sendMessage(color("  &cNo theater spawn set. Use &f/fantasmicshow setspawn &cfirst."));
                }
            }

            case "bypass" -> {
                if (args.length < 2) {
                    sender.sendMessage(color("  &cUsage&f: /fantasmicshow bypass <player>"));
                    return true;
                }
                OfflinePlayer target = Bukkit.getOfflinePlayer(args[1]);
                if (!target.hasPlayedBefore() && !target.isOnline()) {
                    sender.sendMessage(color("  &cPlayer &f" + args[1] + " &cnot found."));
                    return true;
                }
                if (target.isOnline() && target.getPlayer() != null
                        && target.getPlayer().hasPermission("fantasmic.bypass.spawn")) {
                    Bukkit.dispatchCommand(Bukkit.getConsoleSender(),
                            "lp user " + args[1] + " permission unset fantasmic.bypass.spawn");
                    sender.sendMessage(color("  &7Spawn bypass &cremoved &7for &f" + args[1] + "&7."));
                } else {
                    Bukkit.dispatchCommand(Bukkit.getConsoleSender(),
                            "lp user " + args[1] + " permission set fantasmic.bypass.spawn true");
                    sender.sendMessage(color("  &7Spawn bypass &aenabled &7for &f" + args[1] + "&7."));
                }
            }

            case "info" -> {
                sender.sendMessage("");
                sender.sendMessage(color("&5&m                                        "));
                sender.sendMessage("");
                sender.sendMessage(color("  &d&l✦ &f&lFantasmic Theater &d&l✦"));
                sender.sendMessage("");
                sender.sendMessage(color("  &7Server ID&f: &bshow-fantasmic-01"));
                sender.sendMessage(color("  &7Status&f:    " + sm.getStatusColor() + sm.getStatus()));
                sender.sendMessage(color("  &7Players&f:   &d" + Bukkit.getOnlinePlayers().size()));
                sender.sendMessage(color("  &7Spawn&f:     " + (sm.getSpawn() != null ? "&aSet" : "&cNot set")));
                if (sender instanceof Player player) {
                    sender.sendMessage(color("  &7Bypass&f:    "
                            + (player.hasPermission("fantasmic.bypass.spawn") ? "&aActive" : "&cInactive")));
                }
                sender.sendMessage("");
                sender.sendMessage(color("&5&m                                        "));
                sender.sendMessage("");
            }

            case "give" -> {
                if (args.length < 2) {
                    sender.sendMessage(color("  &cUsage&f: /fantasmicshow give <player>"));
                    return true;
                }
                Player target = Bukkit.getPlayer(args[1]);
                if (target == null) {
                    sender.sendMessage(color("  &cPlayer &f" + args[1] + " &cnot found."));
                    return true;
                }
                org.bukkit.inventory.ItemStack item = new org.bukkit.inventory.ItemStack(
                        org.bukkit.Material.NETHER_STAR);
                org.bukkit.inventory.meta.ItemMeta meta = item.getItemMeta();
                meta.setDisplayName(color("&d&lFantasmic!"));
                meta.setLore(java.util.List.of(color("&7Right-click to open the show menu")));
                item.setItemMeta(meta);
                target.getInventory().setItem(4, item);
                sender.sendMessage(color("  &7Given &d&lFantasmic! &7item to &f" + args[1] + "&7."));
            }

            case "setstatus" -> {
                if (args.length < 2) {
                    sender.sendMessage(color("  &cUsage&f: /fantasmicshow setstatus <live/comingsoon/intermission/closed>"));
                    return true;
                }
                switch (args[1].toLowerCase()) {
                    case "live" -> {
                        sm.setStatus("Live", "&a");
                        sender.sendMessage(color("  &7Status updated to &aLive&7."));
                    }
                    case "comingsoon" -> {
                        sm.setStatus("Coming Soon", "&e");
                        sender.sendMessage(color("  &7Status updated to &eComing Soon&7."));
                    }
                    case "intermission" -> {
                        sm.setStatus("Intermission", "&b");
                        sender.sendMessage(color("  &7Status updated to &bIntermission&7."));
                    }
                    case "closed" -> {
                        sm.setStatus("Closed", "&c");
                        sender.sendMessage(color("  &7Status updated to &cClosed&7."));
                    }
                    default ->
                        sender.sendMessage(color("  &cUsage&f: /fantasmicshow setstatus <live/comingsoon/intermission/closed>"));
                }
            }

            case "reload" -> {
                sender.sendMessage(color("  &7Reloading &d&lFantasmic &7plugin..."));
                plugin.reloadConfig();
                sm.load();
                sender.sendMessage(color("  &aFantasmic plugin reloaded successfully."));
            }

            default -> sendHelp(sender);
        }

        return true;
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage("");
        sender.sendMessage(color("&5&m                                        "));
        sender.sendMessage("");
        sender.sendMessage(color("  &d&l✦ &f&lFantasmic Commands &d&l✦"));
        sender.sendMessage("");
        sender.sendMessage(color("  &d/fantasmicshow setspawn &7- Set theater spawn"));
        sender.sendMessage(color("  &d/fantasmicshow delspawn &7- Remove theater spawn"));
        sender.sendMessage(color("  &d/fantasmicshow spawn &7- Teleport to spawn"));
        sender.sendMessage(color("  &d/fantasmicshow bypass &8<player> &7- Toggle spawn bypass"));
        sender.sendMessage(color("  &d/fantasmicshow give &8<player> &7- Give show item"));
        sender.sendMessage(color("  &d/fantasmicshow setstatus &8<status> &7- Change show status"));
        sender.sendMessage(color("  &d/fantasmicshow info &7- Show server info"));
        sender.sendMessage(color("  &d/fantasmicshow reload &7- Reload plugin"));
        sender.sendMessage("");
        sender.sendMessage(color("&5&m                                        "));
        sender.sendMessage("");
    }
}
