package com.armordurabilityshow.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("armordurabilityshow.json");

    public enum DurabilityMode {
        NUMBER,
        PERCENT
    }

    public static final class ElementPos {
        public int x;
        public int y;

        public ElementPos() {}

        public ElementPos(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }

    public boolean enabled = true;
    public boolean showHud = true;
    public boolean showOverhead = true;
    public DurabilityMode durabilityMode = DurabilityMode.NUMBER;
    public boolean showOpponentValueInHud = true;
    public boolean showGapples = true;
    public boolean countEnchantedGapples = false;
    public float maxRange = 32.0f;
    public int combatTimeoutSeconds = 15;
    public float hudScale = 1.0f;
    public float overheadScale = 0.85f;
    public float overheadYOffset = 0.55f;
    public boolean showHudBackground = false;
    public boolean snapToGrid = true;
    public int gridSize = 8;
    public boolean individualElements = false;
    public int hudX = 12;
    public int hudY = 12;
    public Map<String, ElementPos> elementPositions = createDefaultElementPositions();

    private static ModConfig instance;

    private static Map<String, ElementPos> createDefaultElementPositions() {
        Map<String, ElementPos> map = new LinkedHashMap<>();
        map.put("helmet", new ElementPos(12, 12));
        map.put("chestplate", new ElementPos(12, 32));
        map.put("leggings", new ElementPos(12, 52));
        map.put("boots", new ElementPos(12, 72));
        map.put("gapples", new ElementPos(12, 92));
        return map;
    }

    public static ModConfig get() {
        if (instance == null) {
            instance = load();
        }
        return instance;
    }

    public static ModConfig load() {
        ModConfig cfg = null;
        if (Files.exists(CONFIG_PATH)) {
            try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
                cfg = GSON.fromJson(reader, ModConfig.class);
            } catch (Exception ignored) {
            }
        }
        if (cfg == null) {
            cfg = new ModConfig();
        }
        cfg.validate();
        return cfg;
    }

    public void validate() {
        if (durabilityMode == null) {
            durabilityMode = DurabilityMode.NUMBER;
        }
        if (gridSize != 4 && gridSize != 8 && gridSize != 10 && gridSize != 16) {
            gridSize = 8;
        }
        hudScale = clamp(hudScale, 0.5f, 2.5f);
        overheadScale = clamp(overheadScale, 0.5f, 2.0f);
        overheadYOffset = clamp(overheadYOffset, -0.5f, 2.0f);
        maxRange = clamp(maxRange, 4.0f, 64.0f);
        if (combatTimeoutSeconds < 3 || combatTimeoutSeconds > 120) {
            combatTimeoutSeconds = 15;
        }
        if (elementPositions == null) {
            elementPositions = createDefaultElementPositions();
        } else {
            Map<String, ElementPos> defaults = createDefaultElementPositions();
            for (Map.Entry<String, ElementPos> entry : defaults.entrySet()) {
                elementPositions.putIfAbsent(entry.getKey(), entry.getValue());
            }
        }
    }

    public void save() {
        validate();
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(this, writer);
            }
        } catch (IOException ignored) {
        }
    }

    public int snap(int value) {
        if (!snapToGrid || gridSize <= 1) {
            return value;
        }
        return Math.round((float) value / gridSize) * gridSize;
    }

    public void resetPositions() {
        hudX = 12;
        hudY = 12;
        elementPositions = createDefaultElementPositions();
    }

    public ElementPos getElementPos(String key) {
        ElementPos pos = elementPositions.get(key);
        if (pos == null) {
            pos = new ElementPos(12, 12);
            elementPositions.put(key, pos);
        }
        return pos;
    }

    public void cycleGridSize() {
        gridSize = switch (gridSize) {
            case 4 -> 8;
            case 8 -> 10;
            case 10 -> 16;
            default -> 4;
        };
    }

    private static float clamp(float val, float min, float max) {
        return Math.max(min, Math.min(max, val));
    }
}
