package com.bmod.waypoints;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.registry.RegistryKey;
import net.minecraft.world.World;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class WaypointManager {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path SAVE_PATH = FabricLoader.getInstance().getConfigDir().resolve("bmod_waypoints.json");
    private static final int[] COLORS = {0xFFFF4444, 0xFF44FF44, 0xFF4444FF, 0xFFFFFF44, 0xFFFF44FF, 0xFF44FFFF, 0xFFFFAA00};

    private List<Waypoint> waypoints = new ArrayList<>();
    private int colorIndex = 0;
    private final MinecraftClient client = MinecraftClient.getInstance();

    public WaypointManager() {
        load();
    }

    public void addAtCurrentPos() {
        if (client.player == null) return;
        String dim = getDimension();
        double x = client.player.getX();
        double y = client.player.getY();
        double z = client.player.getZ();
        int color = COLORS[colorIndex % COLORS.length];
        colorIndex++;
        String name = "WP " + (waypoints.size() + 1);
        waypoints.add(new Waypoint(name, x, y, z, dim, color));
        save();
        com.bmod.BModClient.sendMessage("§aDodano punkt: §f" + name +
                String.format(" §7(%.0f, %.0f, %.0f)", x, y, z));
    }

    public void add(Waypoint wp) {
        waypoints.add(wp);
        save();
    }

    public void remove(int index) {
        if (index >= 0 && index < waypoints.size()) {
            waypoints.remove(index);
            save();
        }
    }

    public List<Waypoint> getAll() { return waypoints; }

    public List<Waypoint> getForCurrentDimension() {
        String dim = getDimension();
        return waypoints.stream().filter(w -> dim.equals(w.dimension)).toList();
    }

    /** Renders waypoint names + distance on HUD */
    public void renderHud(DrawContext ctx) {
        if (client.player == null || client.world == null) return;
        var list = getForCurrentDimension();
        if (list.isEmpty()) return;

        double px = client.player.getX();
        double py = client.player.getY();
        double pz = client.player.getZ();
        int screenW = client.getWindow().getScaledWidth();
        int y = 60;

        for (Waypoint wp : list) {
            double dist = wp.distanceTo(px, py, pz);
            if (dist > 5000) continue; // don't show very far ones on HUD
            String text = String.format("§f%s §7(%.0fm)", wp.name, dist);
            int textW = client.textRenderer.getWidth(text);
            ctx.drawTextWithShadow(client.textRenderer, text, screenW - textW - 4, y, wp.color);
            y += 11;
        }
    }

    private String getDimension() {
        if (client.world == null) return "overworld";
        RegistryKey<World> key = client.world.getRegistryKey();
        return key.getValue().getPath(); // "overworld" / "the_nether" / "the_end"
    }

    public void save() {
        try (Writer w = Files.newBufferedWriter(SAVE_PATH)) {
            GSON.toJson(waypoints, w);
        } catch (Exception e) {
            System.err.println("[BMod] Failed to save waypoints: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public void load() {
        if (!Files.exists(SAVE_PATH)) return;
        try (Reader r = Files.newBufferedReader(SAVE_PATH)) {
            Type type = new TypeToken<List<Waypoint>>(){}.getType();
            List<Waypoint> loaded = GSON.fromJson(r, type);
            if (loaded != null) waypoints = loaded;
        } catch (Exception e) {
            System.err.println("[BMod] Failed to load waypoints: " + e.getMessage());
        }
    }
}
