package com.bmod;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.*;
import java.nio.file.*;

public class BModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("bmod.json");

    public boolean autoSprintEnabled = true;
    public boolean freeLookEnabled   = false;
    public boolean widgetsEnabled    = true;
    public boolean viewModelEnabled  = false;
    public boolean fastPlaceEnabled  = false;

    // ViewModel offsets
    public float vmMainX  = 0f;
    public float vmMainY  = 0f;
    public float vmMainZ  = 0f;
    public float vmOffX   = 0f;
    public float vmOffY   = 0f;
    public float vmOffZ   = 0f;

    // Widget positions
    public int widgetX = 2;
    public int widgetY = 2;

    public static BModConfig load() {
        if (Files.exists(CONFIG_PATH)) {
            try (Reader r = Files.newBufferedReader(CONFIG_PATH)) {
                return GSON.fromJson(r, BModConfig.class);
            } catch (Exception e) {
                System.err.println("[BMod] Failed to load config: " + e.getMessage());
            }
        }
        BModConfig cfg = new BModConfig();
        cfg.save();
        return cfg;
    }

    public void save() {
        try (Writer w = Files.newBufferedWriter(CONFIG_PATH)) {
            GSON.toJson(this, w);
        } catch (Exception e) {
            System.err.println("[BMod] Failed to save config: " + e.getMessage());
        }
    }
}
