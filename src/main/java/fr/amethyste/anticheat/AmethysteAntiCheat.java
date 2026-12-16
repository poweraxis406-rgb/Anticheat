package fr.amethyste.anticheat;

import fr.amethyste.anticheat.command.AacCommand;
import fr.amethyste.anticheat.discord.DiscordNotifier;
import fr.amethyste.anticheat.packet.PacketRateMonitor;
import fr.amethyste.anticheat.movement.MovementMonitor;
import org.bukkit.plugin.java.JavaPlugin;

public final class AmethysteAntiCheat extends JavaPlugin {
    private PacketRateMonitor packetRateMonitor;
    private DiscordNotifier discordNotifier;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        if (getServer().getPluginManager().getPlugin("packetevents") == null) {
            getLogger().severe("PacketEvents is required. Disabling AmethysteAntiCheat.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        discordNotifier = new DiscordNotifier(this);
        packetRateMonitor = new PacketRateMonitor(this, discordNotifier);
        getServer().getPluginManager().registerEvents(new MovementMonitor(this), this);

        // PacketEvents is declared as a hard dependency; its API is already initialized by the dependency.
        packetRateMonitor.register();

        AacCommand command = new AacCommand(this);
        if (getCommand("aac") != null) {
            getCommand("aac").setExecutor(command);
            getCommand("aac").setTabCompleter(command);
        }

        getLogger().info("AmethysteAntiCheat enabled in TEST mode. No packets are cancelled.");
    }

    @Override
    public void onDisable() {
        if (packetRateMonitor != null) packetRateMonitor.unregister();
        if (discordNotifier != null) discordNotifier.close();
    }

    public void reloadPluginConfig() {
        reloadConfig();
        if (discordNotifier != null) discordNotifier.reload();
        if (packetRateMonitor != null) packetRateMonitor.reload();
    }

    public PacketRateMonitor getPacketRateMonitor() {
        return packetRateMonitor;
    }
}
