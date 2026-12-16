package fr.amethyste.anticheat.packet;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import fr.amethyste.anticheat.AmethysteAntiCheat;
import fr.amethyste.anticheat.discord.DiscordNotifier;
import org.bukkit.Bukkit;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.LongAdder;

public final class PacketRateMonitor {
    private record WindowKey(UUID playerId, long second) {}

    private final AmethysteAntiCheat plugin;
    private final DiscordNotifier discord;
    private final ConcurrentMap<WindowKey, LongAdder> counts = new ConcurrentHashMap<>();
    private PacketListenerAbstract listener;
    private int taskId = -1;
    private volatile int warningThreshold;
    private volatile int criticalThreshold;

    public PacketRateMonitor(AmethysteAntiCheat plugin, DiscordNotifier discord) {
        this.plugin = plugin;
        this.discord = discord;
        reload();
    }

    public void reload() {
        warningThreshold = plugin.getConfig().getInt("packet-rate.warning-per-second", 180);
        criticalThreshold = plugin.getConfig().getInt("packet-rate.critical-per-second", 300);
    }

    public void register() {
        if (!plugin.getConfig().getBoolean("packet-rate.enabled", true)) return;

        listener = new PacketListenerAbstract(PacketListenerPriority.NORMAL) {
            @Override
            public void onPacketReceive(PacketReceiveEvent event) {
                if (event.getUser() == null || event.getUser().getUUID() == null) return;
                long second = System.nanoTime() / 1_000_000_000L;
                WindowKey key = new WindowKey(event.getUser().getUUID(), second);
                counts.computeIfAbsent(key, ignored -> new LongAdder()).increment();
                // Deliberately observe only: never cancel from this first-stage monitor.
            }
        };

        PacketEvents.getAPI().getEventManager().registerListener(listener);
        taskId = Bukkit.getScheduler().scheduleSyncRepeatingTask(plugin, this::flushPreviousWindows, 20L, 20L);
    }

    private void flushPreviousWindows() {
        long currentSecond = System.nanoTime() / 1_000_000_000L;
        counts.forEach((key, counter) -> {
            if (key.second() >= currentSecond) return;
            if (!counts.remove(key, counter)) return;

            int amount = counter.intValue();
            if (amount >= criticalThreshold || amount >= warningThreshold) {
                var player = Bukkit.getPlayer(key.playerId());
                String name = player == null ? key.playerId().toString() : player.getName();
                String level = amount >= criticalThreshold ? "CRITICAL" : "WARNING";
                String message = "[PacketRate] " + name + " received " + amount
                        + " inbound packets in one second (" + level + ").";
                plugin.getLogger().warning(message);
                discord.sendAlert(level, message);
            }
        });
    }

    public void unregister() {
        if (listener != null) PacketEvents.getAPI().getEventManager().unregisterListener(listener);
        if (taskId != -1) Bukkit.getScheduler().cancelTask(taskId);
        counts.clear();
    }

    public int getTrackedWindowCount() {
        return counts.size();
    }
}
