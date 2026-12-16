package fr.amethyste.anticheat.movement;

import fr.amethyste.anticheat.AmethysteAntiCheat;
import org.bukkit.Location;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

public final class MovementMonitor implements Listener {
    private final AmethysteAntiCheat plugin;

    public MovementMonitor(AmethysteAntiCheat plugin) {
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        if (!plugin.getConfig().getBoolean("movement.enabled", true)
                || !plugin.getConfig().getBoolean("movement.collect-samples", true)) return;

        Location from = event.getFrom();
        Location to = event.getTo();
        if (to == null) return;

        double dx = to.getX() - from.getX();
        double dy = to.getY() - from.getY();
        double dz = to.getZ() - from.getZ();

        // This is telemetry only. Bukkit's move event is not treated as a packet-level
        // physics oracle, and no movement is cancelled in this milestone.
        if (plugin.getConfig().getBoolean("logging.movement-samples", false)
                && (dx != 0.0 || dy != 0.0 || dz != 0.0)) {
            plugin.getLogger().fine("[MovementSample] " + event.getPlayer().getName()
                    + " dx=" + dx + " dy=" + dy + " dz=" + dz);
        }
    }
}
