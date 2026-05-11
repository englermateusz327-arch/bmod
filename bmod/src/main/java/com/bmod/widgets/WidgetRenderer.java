package com.bmod.widgets;

import com.bmod.BModClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;

import java.util.ArrayList;
import java.util.List;

public class WidgetRenderer {

    private boolean enabled;
    private final MinecraftClient client = MinecraftClient.getInstance();

    // TPS smoothing
    private double smoothedTps = 20.0;
    private long lastTickTime = System.currentTimeMillis();
    private int tickCount = 0;

    public WidgetRenderer() {
        this.enabled = BModClient.config.widgetsEnabled;
    }

    public void render(DrawContext ctx) {
        if (!enabled || client.player == null) return;

        List<String> lines = buildLines();
        int x = BModClient.config.widgetX;
        int y = BModClient.config.widgetY;
        int lineHeight = 10;

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            // Shadow background for readability
            ctx.drawTextWithShadow(client.textRenderer, line, x, y + i * lineHeight, 0xFFFFFFFF);
        }
    }

    private List<String> buildLines() {
        List<String> lines = new ArrayList<>();

        // FPS
        int fps = client.getCurrentFps();
        String fpsColor = fps >= 60 ? "§a" : fps >= 30 ? "§e" : "§c";
        lines.add("§7FPS: " + fpsColor + fps);

        // Ping
        int ping = getPing();
        String pingColor = ping < 80 ? "§a" : ping < 150 ? "§e" : "§c";
        lines.add("§7Ping: " + pingColor + (ping < 0 ? "N/A" : ping + "ms"));

        // TPS (estimated from server)
        double tps = getEstimatedTps();
        String tpsColor = tps >= 19 ? "§a" : tps >= 15 ? "§e" : "§c";
        lines.add(String.format("§7TPS: %s%.1f", tpsColor, tps));

        // RAM
        long maxMem  = Runtime.getRuntime().maxMemory()  / 1024 / 1024;
        long usedMem = (Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / 1024 / 1024;
        int ramPercent = (int)((usedMem * 100) / Math.max(1, maxMem));
        String ramColor = ramPercent < 60 ? "§a" : ramPercent < 85 ? "§e" : "§c";
        lines.add("§7RAM: " + ramColor + usedMem + "§7/" + maxMem + "MB (" + ramPercent + "%)");

        // Coords
        if (client.player != null) {
            int px = (int) client.player.getX();
            int py = (int) client.player.getY();
            int pz = (int) client.player.getZ();
            lines.add(String.format("§7XYZ: §f%d §7/ §f%d §7/ §f%d", px, py, pz));
        }

        // Biome
        if (client.player != null && client.world != null) {
            var biomeOpt = client.world.getBiome(client.player.getBlockPos());
            String biomeName = biomeOpt.getKey().map(k -> {
                String path = k.getValue().getPath();
                return capitalize(path.replace('_', ' '));
            }).orElse("Nieznany");
            lines.add("§7Biom: §f" + biomeName);
        }

        return lines;
    }

    private int getPing() {
        if (client.getNetworkHandler() == null || client.player == null) return -1;
        PlayerListEntry entry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
        return entry != null ? entry.getLatency() : -1;
    }

    private double getEstimatedTps() {
        // Fabric doesn't expose server TPS directly on client,
        // we estimate from world time delta
        if (client.world == null) return 20.0;
        long now = System.currentTimeMillis();
        long delta = now - lastTickTime;
        if (delta > 0) {
            double rawTps = 1000.0 / delta;
            smoothedTps = smoothedTps * 0.95 + Math.min(rawTps, 20.0) * 0.05;
        }
        lastTickTime = now;
        return Math.min(20.0, smoothedTps);
    }

    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        String[] words = s.split(" ");
        StringBuilder sb = new StringBuilder();
        for (String w : words) {
            if (!w.isEmpty()) sb.append(Character.toUpperCase(w.charAt(0))).append(w.substring(1)).append(" ");
        }
        return sb.toString().trim();
    }

    public void toggle() {
        enabled = !enabled;
        BModClient.config.widgetsEnabled = enabled;
        BModClient.config.save();
    }

    public boolean isEnabled() { return enabled; }
}
