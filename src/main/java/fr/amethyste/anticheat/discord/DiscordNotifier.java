package fr.amethyste.anticheat.discord;

import fr.amethyste.anticheat.AmethysteAntiCheat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class DiscordNotifier implements AutoCloseable {
    private final AmethysteAntiCheat plugin;
    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5)).build();
    private final ExecutorService executor = Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(r, "AmethysteAC-Discord");
        thread.setDaemon(true);
        return thread;
    });
    private volatile boolean enabled;
    private volatile String webhookUrl = "";
    private volatile String minimumLevel = "WARNING";

    public DiscordNotifier(AmethysteAntiCheat plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        enabled = plugin.getConfig().getBoolean("discord.enabled", false);
        webhookUrl = plugin.getConfig().getString("discord.webhook-url", "");
        minimumLevel = plugin.getConfig().getString("discord.minimum-alert-level", "WARNING");
    }

    public void sendAlert(String level, String message) {
        if (!enabled || webhookUrl.isBlank()) return;
        if ("CRITICAL".equals(level) && "CRITICAL".equalsIgnoreCase(minimumLevel)) {
            // Critical alerts are always permitted.
        } else if ("WARNING".equals(level) && !"WARNING".equalsIgnoreCase(minimumLevel)) {
            return;
        }

        String payload = "{\"content\":\"" + escape(message) + "\"}";
        executor.submit(() -> {
            try {
                HttpRequest request = HttpRequest.newBuilder(URI.create(webhookUrl))
                        .timeout(Duration.ofSeconds(8))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(payload))
                        .build();
                client.send(request, HttpResponse.BodyHandlers.discarding());
            } catch (Exception exception) {
                plugin.getLogger().warning("Discord webhook delivery failed: " + exception.getMessage());
            }
        });
    }

    private String escape(String value) {
        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "");
    }

    @Override
    public void close() {
        executor.shutdown();
    }
}
