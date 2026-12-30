package com.nikarho.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class NikarhoConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("nikarho-client.json");

    public boolean triggerBotEnabled = true;
    public double triggerCooldown = 0.94;
    public int triggerRandomDelayMs = 28;
    public boolean triggerOnlyWeapons = true;
    public boolean triggerOnlyCrits = false;
    public boolean triggerSmartCombo = true;
    public boolean triggerSmartCrits = true;
    public boolean triggerWTapEnabled = true;
    public int triggerWTapDelayMs = 70;
    public boolean triggerPauseInInventory = true;
    public boolean triggerIgnoreWhileUsing = true;
    public boolean triggerPlayers = true;
    public boolean triggerMobs = false;
    public double triggerReach = 3.00;

    public boolean espEnabled = true;
    public boolean espThroughWalls = true;
    public float espRed = 0.055f;
    public float espGreen = 0.647f;
    public float espBlue = 0.914f;
    public double espMaxDistance = 64.0;
    public boolean lowFireEnabled = true;
    public float lowFireOffset = 0.34f;
    public float lowFireScale = 0.45f;

    public boolean optimizationEnabled = true;
    public boolean autoSprint = true;
    public boolean showClientInfo = true;

    public String selectedOutfit = "Санта Клаус";
    public String selectedSwordRp = "Неоновый Аметист";
    public String selectedArmorRp = "Кристалл Зимы";
    public String selectedTotemRp = "Тотем Санты";

    public void load() {
        try {
            if (Files.exists(FILE)) {
                String json = Files.readString(FILE);
                NikarhoConfig loaded = GSON.fromJson(json, NikarhoConfig.class);
                if (loaded != null) {
                    this.triggerBotEnabled = loaded.triggerBotEnabled;
                    this.triggerCooldown = loaded.triggerCooldown;
                    this.triggerRandomDelayMs = loaded.triggerRandomDelayMs;
                    this.triggerOnlyWeapons = loaded.triggerOnlyWeapons;
                    this.triggerOnlyCrits = loaded.triggerOnlyCrits;
                    this.triggerSmartCombo = loaded.triggerSmartCombo;
                    this.triggerSmartCrits = loaded.triggerSmartCrits;
                    this.triggerWTapEnabled = loaded.triggerWTapEnabled;
                    this.triggerWTapDelayMs = loaded.triggerWTapDelayMs;
                    this.triggerPauseInInventory = loaded.triggerPauseInInventory;
                    this.triggerIgnoreWhileUsing = loaded.triggerIgnoreWhileUsing;
                    this.triggerPlayers = loaded.triggerPlayers;
                    this.triggerMobs = loaded.triggerMobs;
                    this.triggerReach = loaded.triggerReach;
                    this.espEnabled = loaded.espEnabled;
                    this.espThroughWalls = loaded.espThroughWalls;
                    this.espRed = loaded.espRed;
                    this.espGreen = loaded.espGreen;
                    this.espBlue = loaded.espBlue;
                    this.espMaxDistance = loaded.espMaxDistance;
                    this.lowFireEnabled = loaded.lowFireEnabled;
                    this.lowFireOffset = loaded.lowFireOffset;
                    this.lowFireScale = loaded.lowFireScale;
                    this.optimizationEnabled = loaded.optimizationEnabled;
                    this.autoSprint = loaded.autoSprint;
                    this.showClientInfo = loaded.showClientInfo;
                    this.selectedOutfit = loaded.selectedOutfit;
                    this.selectedSwordRp = loaded.selectedSwordRp;
                    this.selectedArmorRp = loaded.selectedArmorRp;
                    this.selectedTotemRp = loaded.selectedTotemRp;
                }
            }
        } catch (IOException ignored) {}
    }

    public void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(this));
        } catch (IOException ignored) {}
    }
}
