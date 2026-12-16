package fr.amethyste.anticheat.command;

import fr.amethyste.anticheat.AmethysteAntiCheat;
import org.bukkit.ChatColor;
import org.bukkit.command.*;

import java.util.List;

public final class AacCommand implements CommandExecutor, TabCompleter {
    private final AmethysteAntiCheat plugin;

    public AacCommand(AmethysteAntiCheat plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("amethysteac.admin")) {
            sender.sendMessage(ChatColor.RED + "Tu n'as pas la permission.");
            return true;
        }
        if (args.length == 0 || args[0].equalsIgnoreCase("status")) {
            sender.sendMessage(ChatColor.LIGHT_PURPLE + "[AmethysteAntiCheat] "
                    + ChatColor.GREEN + "Actif — mode TEST (observation uniquement).");
            sender.sendMessage(ChatColor.GRAY + "Aucun paquet n'est annulé et aucune sanction n'est appliquée.");
            return true;
        }
        if (args[0].equalsIgnoreCase("reload")) {
            plugin.reloadPluginConfig();
            sender.sendMessage(ChatColor.GREEN + "Configuration rechargée.");
            return true;
        }
        sender.sendMessage(ChatColor.YELLOW + "Usage : /aac <status|reload>");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) return List.of("status", "reload");
        return List.of();
    }
}
