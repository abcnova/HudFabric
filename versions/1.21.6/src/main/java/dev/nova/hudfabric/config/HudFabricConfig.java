package dev.nova.hudfabric.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.AtomicMoveNotSupportedException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

public final class HudFabricConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("hudfabric.json");

    public static final int SCOREBOARD_CUSTOM = 0;
    public static final int SCOREBOARD_VANILLA = 1;
    public static final int SCOREBOARD_HIDDEN = 2;
    public static final int CROSSHAIR_VANILLA = 0;
    public static final int CROSSHAIR_CROSS = 1;
    public static final int CROSSHAIR_CIRCLE = 2;
    public static final int CROSSHAIR_DOT = 3;
    public static final int CROSSHAIR_PIXELS = 4;

    public int configVersion = 23;
    public int hudEditorButtonX = -1;
    public int hudEditorButtonY = -1;
    public int scoreboardMode = SCOREBOARD_CUSTOM;
    public boolean scoreboardEnabled = true;
    public float scoreboardScale = 1.0f;
    public int scoreboardX = 300;
    public int scoreboardY = 34;
    public int scoreboardWidth = 168;
    public boolean scoreboardAutoWidth = true;
    public int scoreboardMaxRows = 15;
    public int scoreboardRadius = 5;
    public int scoreboardBackground = 0xB0101218;
    public int scoreboardAccent = 0xFF66E3FF;
    public int scoreboardText = 0xFFEAF0FF;
    public int scoreboardTitle = 0xFFFFFFFF;
    public boolean scoreboardServerColors = true;

    public boolean statsEnabled = true;
    public int statsDisplayMode = 0;
    public float statsScale = 1.0f;
    public int statsX = 8;
    public int statsY = 8;
    public int statsBackground = 0x98101218;
    public int statsAccent = 0xFF7C5CFF;
    public int statsText = 0xFFEAF0FF;
    public int statsRadius = 5;

    public boolean coordsEnabled = true;
    public boolean coordsShowDirection = false;
    public boolean coordsShowX = true;
    public boolean coordsShowY = true;
    public boolean coordsShowZ = true;
    public boolean coordsShowBiome = true;
    public boolean coordsShowLight = false;
    public boolean coordsShowTime = false;
    public float coordsScale = 1.0f;
    public int coordsX = 8;
    public int coordsY = 48;
    public int coordsWidth = 116;
    public int coordsRadius = 5;
    public int coordsBackground = 0x98101218;
    public int coordsText = 0xFFEAF0FF;

    public boolean effectsEnabled = true;
    public float effectsScale = 1.18f;
    public int effectsX = 140;
    public int effectsY = 8;
    public int effectsWidth = 150;
    public int effectsRadius = 4;
    public int effectsBackground = 0x98101218;
    public int effectsText = 0xFFEAF0FF;
    public boolean hideVanillaEffects = true;

    public boolean cpsEnabled = true;
    public boolean cpsShowKeystrokes = false;
    public int cpsDisplayMode = 0;
    public int cpsKeyIdleColor = 0xD0223443;
    public int cpsKeyPressedColor = 0xE23CDCCB;
    public float cpsScale = 1.0f;
    public int cpsX = 96;
    public int cpsY = 8;
    public int cpsWidth = 92;
    public int cpsRadius = 5;
    public int cpsBackground = 0x98101218;
    public int cpsText = 0xFFEAF0FF;

    public int cpsPanelWidth() { return cpsShowKeystrokes ? Math.max(104, cpsWidth) : cpsWidth; }
    public int cpsPanelHeight() { return cpsShowKeystrokes ? 90 : 22; }

    public boolean equipmentEnabled = true;
    public boolean equipmentHideUndamaged = false;
    public float equipmentScale = 1.15f;
    public int equipmentX = 140;
    public int equipmentY = 100;
    public int equipmentWidth = 150;
    public int equipmentRadius = 4;
    public int equipmentBackground = 0x98101218;
    public int equipmentText = 0xFFEAF0FF;
    public int equipmentMode = 0;
    public int equipmentHotbarSide = 0;
    public int equipmentDurabilityDisplay = 0;
    public boolean equipmentWarning = false;
    public int equipmentWarningPercent = 10;
    public boolean equipmentBreakWarningEnabled = false;
    public boolean equipmentBreakWarningSound = false;
    public int equipmentHotbarX = -1;
    public int equipmentHotbarY = -1;
    public boolean equipmentHotbarBackground = true;
    public boolean equipmentHotbarSeparate = false;
    public int[] equipmentSlotX = {-1, -1, -1, -1};
    public int[] equipmentSlotY = {-1, -1, -1, -1};

    public boolean inventoryCountersEnabled = false;
    public boolean inventoryCountersHideArrowWithoutBow = false;
    public int inventoryCountersX = 8;
    public int inventoryCountersY = 174;
    public float inventoryCountersScale = 1.0f;
    public boolean noteBoardEnabled = false;
    public int noteBoardX = 8;
    public int noteBoardY = 212;
    public float noteBoardScale = 1.0f;
    public String noteBoardText = "";
    public boolean referenceImageEnabled = false;
    public int referenceImageX = 20;
    public int referenceImageY = 20;
    public int referenceImageWidth = 180;

    public boolean customCrosshair = true;
    public boolean hideVanillaCrosshair = true;
    public int crosshairMode = CROSSHAIR_CROSS;
    public int crosshairSize = 4;
    public int crosshairGap = 2;
    public int crosshairThickness = 1;
    public int crosshairColor = 0xFFEAF0FF;
    public boolean crosshairDot = false;
    public boolean crosshairOutline = true;
    public int crosshairOutlineThickness = 1;
    public int crosshairOutlineColor = 0xD0000000;
    public int[] crosshairPixels = defaultCrosshairPixels();
    public int crosshairBrushColor = 0xFFEAF0FF;
    public boolean crosshairIndicator = true;
    public boolean jumpResetEnabled = false;
    public int jumpResetMode = 0;
    public int jumpResetX = 210;
    public int jumpResetY = 90;
    public float jumpResetScale = 1.0f;
    public int jumpResetWidth = 128;
    public int jumpResetRadius = 6;
    public int jumpResetBackground = 0xC0101218;
    public int jumpResetText = 0xFFEAF0FF;
    public int jumpResetDisplayTicks = 50;

    public boolean hideVanillaScoreboard = true;
    public boolean autoRespawn = false;
    public boolean autoReconnect = false;
    public int autoRespawnDelayTicks = 30;
    public int autoReconnectDelaySeconds = 5;
    public int autoReconnectMaxAttempts = 5;
    public boolean autoReconnectBackoff = true;
    public boolean hideHudInScreens = false;
    public boolean effectsDurationBars = false;
    public boolean customBlockOutline = false;
    public int blockOutlineColor = 0xFF64A8FF;
    public Map<String, ServerProfile> serverProfiles = new LinkedHashMap<>();
    public Map<String, String> namedProfiles = new LinkedHashMap<>();
    public Map<String, String> namedModuleProfiles = new LinkedHashMap<>();
    public String activeProfileName = "";
    /** Server key -> profile that loads automatically there. Stays local, never shared. */
    public Map<String, String> serverBindings = new LinkedHashMap<>();

    /** Restore exactly the defaults of a fresh installation for one module or all settings. */
    public void reset(String scope) {
        HudFabricConfig defaults = new HudFabricConfig();
        for (Field field : HudFabricConfig.class.getFields()) {
            if (Modifier.isStatic(field.getModifiers())) continue;
            String name = field.getName();
            if (name.equals("configVersion") || name.equals("serverProfiles") || name.equals("namedProfiles")
                    || name.equals("activeProfileName") || name.equals("namedModuleProfiles") || name.equals("serverBindings")) continue;
            boolean matches = switch (scope) {
                case "ALL" -> true;
                case "SCOREBOARD" -> name.startsWith("scoreboard") || name.equals("hideVanillaScoreboard");
                case "STATS" -> name.startsWith("stats");
                case "COORDS" -> name.startsWith("coords");
                case "EFFECTS" -> name.startsWith("effects") || name.equals("hideVanillaEffects");
                case "EQUIPMENT" -> name.startsWith("equipment");
                case "INVENTORY_COUNTERS" -> name.startsWith("inventoryCounters");
                case "NOTE_BOARD" -> name.startsWith("noteBoard");
                case "CPS" -> name.startsWith("cps");
                case "JUMP_RESET" -> name.startsWith("jumpReset");
                case "BLOCK_OUTLINE" -> name.equals("customBlockOutline") || name.equals("blockOutlineColor");
                case "REFERENCE_IMAGE" -> name.startsWith("referenceImage");
                case "CROSSHAIR" -> name.startsWith("crosshair") || name.equals("customCrosshair") || name.equals("hideVanillaCrosshair");
                case "EXTRAS" -> name.startsWith("autoRespawn") || name.startsWith("autoReconnect") || name.equals("hideHudInScreens")
                        || name.startsWith("hudEditorButton") ;
                default -> false;
            };
            if (!matches) continue;
            try {
                Object value = field.get(defaults);
                field.set(this, value instanceof int[] array ? array.clone() : value);
            } catch (IllegalAccessException e) {
                throw new IllegalStateException("Cannot reset HudFabric setting: " + name, e);
            }
        }
        if (scope.equals("ALL")) serverProfiles.clear();
        clamped();
    }

    public static HudFabricConfig load() {
        if (Files.exists(PATH)) {
            try {
                HudFabricConfig loaded = GSON.fromJson(Files.readString(PATH), HudFabricConfig.class);
                if (loaded != null) {
                    int previousVersion = loaded.configVersion;
                    loaded.migrate();
                    loaded.clamped();
                    if (loaded.configVersion != previousVersion) loaded.save();
                    return loaded;
                }
                throw new com.google.gson.JsonParseException("Empty HudFabric config");
            } catch (IOException | RuntimeException ignored) {
                if (!Files.isRegularFile(PATH)) return new HudFabricConfig();
                Path backups = PATH.resolveSibling("hudfabric").resolve("backups");
                String stamp = java.time.LocalDateTime.now().format(
                        java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS"));
                try {
                    Files.createDirectories(backups);
                    Files.move(PATH, backups.resolve("hudfabric-invalid-" + stamp + ".json"));
                } catch (IOException backupFailed) {
                    return new HudFabricConfig();
                }
            }
        }

        HudFabricConfig created = new HudFabricConfig();
        created.save();
        return created;
    }

    public void save() {
        // Never overwrite a config created by a newer schema with this older build.
        if (configVersion > 23) return;
        Path temporary = PATH.resolveSibling("hudfabric.json.tmp");
        try {
            Files.createDirectories(PATH.getParent());
            HudFabricProfiles.syncActive(this);
            try (Writer writer = Files.newBufferedWriter(temporary)) {
                GSON.toJson(clamped(), writer);
            }
            try {
                Files.move(temporary, PATH, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(temporary, PATH, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ignored) {
            try { Files.deleteIfExists(temporary); } catch (IOException ignoredCleanup) { }
        }
    }

    public HudFabricConfig clamped() {
        hudEditorButtonX = clamp(hudEditorButtonX, -1, 10000);
        hudEditorButtonY = clamp(hudEditorButtonY, -1, 10000);
        if (!scoreboardEnabled) {
            scoreboardMode = hideVanillaScoreboard ? SCOREBOARD_HIDDEN : SCOREBOARD_VANILLA;
            scoreboardEnabled = true;
        }
        scoreboardMode = clamp(scoreboardMode, SCOREBOARD_CUSTOM, SCOREBOARD_HIDDEN);
        scoreboardScale = clamp(scoreboardScale, 0.5f, 2.5f);
        scoreboardX = clamp(scoreboardX, 0, 10000);
        scoreboardY = clamp(scoreboardY, 0, 10000);
        scoreboardWidth = clamp(scoreboardWidth, 90, 420);
        scoreboardMaxRows = clamp(scoreboardMaxRows, 5, 30);
        scoreboardRadius = clamp(scoreboardRadius, 0, 12);
        statsScale = clamp(statsScale, 0.5f, 2.5f);
        statsX = clamp(statsX, 0, 10000);
        statsY = clamp(statsY, 0, 10000);
        statsRadius = clamp(statsRadius, 0, 12);
        coordsScale = clamp(coordsScale, 0.5f, 2.5f);
        coordsX = clamp(coordsX, 0, 10000);
        coordsY = clamp(coordsY, 0, 10000);
        coordsWidth = clamp(coordsWidth, (coordsShowLight || coordsShowTime) ? 116 : 92, 280);
        coordsRadius = clamp(coordsRadius, 0, 12);
        if (coordsBackground == 0 && coordsText == 0) {
            coordsBackground = 0x98101218;
            coordsText = 0xFFEAF0FF;
        }
        effectsScale = clamp(effectsScale, 0.5f, 2.5f);
        effectsX = clamp(effectsX, 0, 10000);
        effectsY = clamp(effectsY, 0, 10000);
        effectsWidth = clamp(effectsWidth, 110, 320);
        effectsRadius = clamp(effectsRadius, 0, 12);
        if (effectsBackground == 0 && effectsText == 0) {
            effectsBackground = 0x98101218;
            effectsText = 0xFFEAF0FF;
        }
        cpsScale = clamp(cpsScale, 0.5f, 2.5f);
        cpsX = clamp(cpsX, 0, 10000);
        cpsY = clamp(cpsY, 0, 10000);
        cpsWidth = clamp(cpsWidth, 72, 240);
        cpsRadius = clamp(cpsRadius, 0, 12);
        autoRespawnDelayTicks = clamp(autoRespawnDelayTicks, 20, 100);
        autoReconnectDelaySeconds = clamp(autoReconnectDelaySeconds, 1, 60);
        autoReconnectMaxAttempts = clamp(autoReconnectMaxAttempts, 1, 10);
        equipmentScale = clamp(equipmentScale, 0.5f, 2.5f);
        equipmentX = clamp(equipmentX, 0, 10000);
        equipmentY = clamp(equipmentY, 0, 10000);
        equipmentWidth = clamp(equipmentWidth, 120, 320);
        equipmentRadius = clamp(equipmentRadius, 0, 12);
        equipmentMode = clamp(equipmentMode, 0, 1);
        equipmentHotbarSide = clamp(equipmentHotbarSide, 0, 1);
        equipmentDurabilityDisplay = clamp(equipmentDurabilityDisplay, 0, 2);
        equipmentWarningPercent = clamp(equipmentWarningPercent, 1, 50);
        inventoryCountersX = clamp(inventoryCountersX, 0, 10000);
        inventoryCountersY = clamp(inventoryCountersY, 0, 10000);
        inventoryCountersScale = clamp(inventoryCountersScale, 0.5f, 2.5f);
        noteBoardX = clamp(noteBoardX, 0, 10000);
        noteBoardY = clamp(noteBoardY, 0, 10000);
        noteBoardScale = clamp(noteBoardScale, 0.5f, 2.5f);
        if (noteBoardText == null) noteBoardText = "";
        referenceImageX = clamp(referenceImageX, 0, 10000);
        referenceImageY = clamp(referenceImageY, 0, 10000);
        referenceImageWidth = clamp(referenceImageWidth, 32, 600);
        noteBoardText = noteBoardText.substring(0, Math.min(noteBoardText.length(), 324));
        equipmentHotbarX = clamp(equipmentHotbarX, -1, 10000);
        equipmentHotbarY = clamp(equipmentHotbarY, -1, 10000);
        if (equipmentSlotX == null || equipmentSlotX.length != 4) equipmentSlotX = new int[]{-1, -1, -1, -1};
        if (equipmentSlotY == null || equipmentSlotY.length != 4) equipmentSlotY = new int[]{-1, -1, -1, -1};
        for (int i = 0; i < 4; i++) { equipmentSlotX[i] = clamp(equipmentSlotX[i], -1, 10000); equipmentSlotY[i] = clamp(equipmentSlotY[i], -1, 10000); }
        if (equipmentBackground == 0 && equipmentText == 0) {
            equipmentBackground = 0x98101218;
            equipmentText = 0xFFEAF0FF;
        }
        crosshairMode = clamp(crosshairMode, CROSSHAIR_VANILLA, CROSSHAIR_PIXELS);
        if (crosshairPixels == null || crosshairPixels.length != 17 * 17) crosshairPixels = defaultCrosshairPixels();
        if ((crosshairBrushColor >>> 24) == 0) crosshairBrushColor = crosshairColor;
        crosshairSize = clamp(crosshairSize, 2, 32);
        crosshairGap = clamp(crosshairGap, 0, 16);
        crosshairThickness = clamp(crosshairThickness, 1, 8);
        crosshairOutlineThickness = clamp(crosshairOutlineThickness, 1, 4);
        jumpResetMode = clamp(jumpResetMode, 0, 1); jumpResetX = clamp(jumpResetX, 0, 10000); jumpResetY = clamp(jumpResetY, 0, 10000);
        jumpResetWidth = clamp(jumpResetWidth, 92, 260); jumpResetRadius = clamp(jumpResetRadius, 0, 12);
        jumpResetScale = clamp(jumpResetScale, 0.5f, 2.5f); jumpResetDisplayTicks = clamp(jumpResetDisplayTicks, 20, 100);
        if (serverProfiles == null) {
            serverProfiles = new LinkedHashMap<>();
        }
        if (namedProfiles == null) namedProfiles = new LinkedHashMap<>();
        if (namedModuleProfiles == null) namedModuleProfiles = new LinkedHashMap<>();
        else {
            Map<String, String> cleanProfiles = new LinkedHashMap<>();
            namedModuleProfiles.forEach((key, value) -> {
                if (cleanProfiles.size() < 256 && key != null && key.matches("(scoreboard|stats|coords|effects|equipment|cps|inventory_counters|note_board|crosshair|jump_reset|block_outline|reference_image)::[A-Za-z0-9 _-]{1,32}")
                        && value != null && value.length() <= 24_000) cleanProfiles.put(key, value);
            });
            namedModuleProfiles = cleanProfiles;
        }
        if (activeProfileName == null) activeProfileName = "";
        if (serverBindings == null) serverBindings = new LinkedHashMap<>();
        return this;
    }

    /** While a named profile is active, it owns the layout; per-server copies must not change it. */
    private boolean namedProfileActive() {
        return activeProfileName != null && !activeProfileName.isBlank() && namedProfiles != null && namedProfiles.containsKey(activeProfileName);
    }

    public void saveActiveProfile(String key) {
        if (key == null || key.isBlank() || namedProfileActive()) {
            return;
        }
        ServerProfile existing = serverProfiles.get(key);
        ServerProfile updated = ServerProfile.from(this);
        if (existing != null) updated.visitCount = existing.visitCount;
        serverProfiles.put(key, updated);
    }

    public void applyProfile(String key) {
        if (key == null || key.isBlank() || namedProfileActive()) {
            return;
        }
        ServerProfile profile = serverProfiles.get(key);
        if (profile == null) {
            ServerProfile template = serverProfiles.values().stream()
                    .max((a, b) -> Integer.compare(a.visitCount, b.visitCount)).orElse(null);
            if (template != null) template.applyTo(this);
            serverProfiles.put(key, ServerProfile.from(this));
            return;
        }
        profile.applyTo(this);
        clamped();
    }

    public void recordServerVisit(String key) {
        ServerProfile profile = serverProfiles.get(key);
        if (profile != null) profile.visitCount = Math.min(Integer.MAX_VALUE, profile.visitCount + 1);
    }

    private void migrate() {
        if (configVersion < 2) {
            scoreboardMode = SCOREBOARD_CUSTOM;
            scoreboardBackground = 0xB0101218;
            scoreboardAccent = 0xFF66E3FF;
            scoreboardText = 0xFFEAF0FF;
            scoreboardTitle = 0xFFFFFFFF;
            statsBackground = 0x98101218;
            statsAccent = 0xFF7C5CFF;
            statsText = 0xFFEAF0FF;
            crosshairSize = 4;
            crosshairGap = 2;
            crosshairThickness = 1;
            crosshairColor = 0xFFEAF0FF;
            configVersion = 2;
        }
        if (configVersion < 3) {
            scoreboardAccent = 0xFF66E3FF;
            statsAccent = 0xFF7C5CFF;
            scoreboardRadius = 0;
            statsRadius = 0;
            crosshairDot = false;
            configVersion = 3;
        }
        if (configVersion < 4) {
            crosshairMode = customCrosshair ? CROSSHAIR_CROSS : CROSSHAIR_VANILLA;
            scoreboardRadius = 0;
            statsRadius = 0;
            configVersion = 4;
        }
        if (configVersion < 5) {
            scoreboardServerColors = true;
            autoRespawn = false;
            configVersion = 5;
        }
        if (configVersion < 6) {
            customBlockOutline = false;
            blockOutlineColor = 0xFF64A8FF;
            if (serverProfiles == null) {
                serverProfiles = new LinkedHashMap<>();
            }
            configVersion = 6;
        }
        if (configVersion < 7) {
            coordsEnabled = true;
            coordsScale = 1.0f;
            coordsX = 8;
            coordsY = 44;
            coordsWidth = 116;
            coordsRadius = 0;
            effectsEnabled = true;
            effectsScale = 1.0f;
            effectsX = 8;
            effectsY = 84;
            effectsWidth = 150;
            effectsRadius = 0;
            equipmentEnabled = true;
            equipmentHideUndamaged = false;
            equipmentScale = 1.0f;
            equipmentX = 8;
            equipmentY = 140;
            equipmentWidth = 150;
            equipmentRadius = 0;
            configVersion = 7;
        }
        if (configVersion < 8) {
            coordsBackground = 0x98101218;
            coordsText = 0xFFEAF0FF;
            coordsWidth = Math.max(coordsWidth, 116);
            effectsScale = Math.max(effectsScale, 1.18f);
            effectsWidth = Math.max(effectsWidth, 150);
            effectsRadius = Math.max(effectsRadius, 4);
            effectsBackground = 0x98101218;
            effectsText = 0xFFEAF0FF;
            equipmentScale = Math.max(equipmentScale, 1.15f);
            equipmentWidth = Math.max(equipmentWidth, 150);
            equipmentRadius = Math.max(equipmentRadius, 4);
            equipmentBackground = 0x98101218;
            equipmentText = 0xFFEAF0FF;
            autoReconnect = false;
            configVersion = 8;
        }
        if (configVersion < 9) {
            crosshairOutline = true;
            crosshairOutlineThickness = 1;
            crosshairOutlineColor = 0xD0000000;
            configVersion = 9;
        }
        if (configVersion < 10) {
            cpsEnabled = true;
            cpsShowKeystrokes = false;
            cpsKeyIdleColor = 0xD0223443;
            cpsKeyPressedColor = 0xE23CDCCB;
            cpsScale = 1.0f;
            cpsX = 96;
            cpsY = 8;
            cpsWidth = 92;
            cpsRadius = 5;
            cpsBackground = 0x98101218;
            cpsText = 0xFFEAF0FF;
            autoRespawnDelayTicks = 30;
            autoReconnectDelaySeconds = 5;
            configVersion = 10;
        }
        if (configVersion < 11) {
            equipmentMode = 0;
            equipmentHotbarSide = 0;
            equipmentDurabilityDisplay = 0;
            equipmentWarning = false;
            equipmentWarningPercent = 10;
            configVersion = 11;
        }
        if (configVersion < 12) {
            equipmentHotbarX = -1;
            equipmentHotbarY = -1;
            equipmentHotbarBackground = true;
            crosshairIndicator = true;
            configVersion = 12;
        }
        if (configVersion < 13) {
            equipmentHotbarSeparate = false;
            equipmentSlotX = new int[]{-1, -1, -1, -1};
            equipmentSlotY = new int[]{-1, -1, -1, -1};
            configVersion = 13;
        }
        if (configVersion < 14) {
            jumpResetEnabled = false; jumpResetX = 210; jumpResetY = 90; jumpResetScale = 1.0f;
            jumpResetBackground = 0xC0101218; jumpResetText = 0xFFEAF0FF; jumpResetDisplayTicks = 50;
            configVersion = 14;
        }
        if (configVersion < 15) {
            jumpResetMode = 0; jumpResetWidth = 128; jumpResetRadius = 6; jumpResetDisplayTicks = 30;
            configVersion = 15;
        }
        if (configVersion < 16) {
            equipmentHotbarX = -1; equipmentHotbarY = -1;
            equipmentSlotX = new int[]{-1, -1, -1, -1}; equipmentSlotY = new int[]{-1, -1, -1, -1};
            configVersion = 16;
        }
        if (configVersion < 17) {
            equipmentBreakWarningEnabled = false;
            equipmentBreakWarningSound = false;
            inventoryCountersEnabled = false;
            inventoryCountersHideArrowWithoutBow = false;
            inventoryCountersX = 8; inventoryCountersY = 174; inventoryCountersScale = 1.0f;
            noteBoardEnabled = false;
            noteBoardX = 8; noteBoardY = 212; noteBoardScale = 1.0f; noteBoardText = "";
            configVersion = 17;
        }
        if (configVersion < 18) {
            hudEditorButtonX = -1;
            hudEditorButtonY = -1;
            configVersion = 18;
        }
        if (configVersion < 19) {
            if (namedProfiles == null) namedProfiles = new LinkedHashMap<>();
            if (namedModuleProfiles == null) namedModuleProfiles = new LinkedHashMap<>();
            if (activeProfileName == null) activeProfileName = "";
            configVersion = 19;
        }
        if (configVersion < 20) {
            coordsShowX = true; coordsShowY = true; coordsShowZ = true; coordsShowBiome = true;
            configVersion = 20;
        }
        if (configVersion < 21) {
            hideHudInScreens = false;
            configVersion = 21;
        }
        if (configVersion < 22) {
            coordsShowLight = false;
            coordsShowTime = false;
            configVersion = 22;
        }
        if (configVersion < 23) {
            statsDisplayMode = 0;
            cpsDisplayMode = 0;
            configVersion = 23;
        }
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static int[] defaultCrosshairPixels() {
        int[] pixels = new int[17 * 17];
        for (int i = 5; i <= 11; i++) { pixels[8 * 17 + i] = 0xFFEAF0FF; pixels[i * 17 + 8] = 0xFFEAF0FF; }
        return pixels;
    }

    public int crosshairPixel(int x, int y) {
        return crosshairPixels != null && crosshairPixels.length == 17 * 17 ? crosshairPixels[y * 17 + x] : 0;
    }

    public static final class ServerProfile {
        // Complete module settings for new profiles. Older profiles retain their legacy fields.
        public com.google.gson.JsonObject moduleSettings;

        private static boolean isModuleSetting(java.lang.reflect.Field field) {
            if (java.lang.reflect.Modifier.isStatic(field.getModifiers())) return false;
            String name = field.getName();
            return name.startsWith("scoreboard") || name.startsWith("stats") || name.startsWith("coords")
                    || name.startsWith("effects") || name.startsWith("equipment") || name.startsWith("cps")
                    || name.startsWith("inventoryCounters") || name.startsWith("noteBoard")
                    || name.startsWith("referenceImage") || name.startsWith("crosshair") || name.startsWith("jumpReset")
                    || name.equals("customCrosshair") || name.equals("hideVanillaCrosshair")
                    || name.equals("hideVanillaScoreboard") || name.equals("hideVanillaEffects")
                    || name.equals("customBlockOutline") || name.equals("blockOutlineColor");
        }

        private static com.google.gson.JsonObject captureModules(HudFabricConfig config) {
            com.google.gson.JsonObject result = new com.google.gson.JsonObject();
            for (java.lang.reflect.Field field : HudFabricConfig.class.getFields()) {
                if (!isModuleSetting(field)) continue;
                try {
                    result.add(field.getName(), GSON.toJsonTree(field.get(config)));
                } catch (IllegalAccessException e) {
                    throw new IllegalStateException("Cannot save HUD setting", e);
                }
            }
            return result;
        }

        private void restoreModules(HudFabricConfig config) {
            if (moduleSettings == null) return;
            for (java.lang.reflect.Field field : HudFabricConfig.class.getFields()) {
                if (!isModuleSetting(field) || !moduleSettings.has(field.getName())) continue;
                try {
                    com.google.gson.JsonElement value = moduleSettings.get(field.getName());
                    if (value.isJsonNull() && field.getType().isPrimitive()) continue;
                    field.set(config, GSON.fromJson(value, field.getGenericType()));
                } catch (IllegalAccessException | RuntimeException ignored) {
                    // A malformed individual setting must not prevent the rest of the profile loading.
                }
            }
        }

        public int scoreboardMode;
        public float scoreboardScale;
        public int scoreboardX;
        public int scoreboardY;
        public int scoreboardWidth;
        public int scoreboardMaxRows = 15;
        public int visitCount;
        public int scoreboardRadius;
        public int scoreboardBackground;
        public int scoreboardAccent = 0xFF66E3FF;
        public int scoreboardText;
        public int scoreboardTitle;
        public boolean scoreboardServerColors;
        public boolean statsEnabled;
        public int statsDisplayMode;
        public float statsScale;
        public int statsX;
        public int statsY;
        public int statsBackground;
        public int statsText;
        public int statsRadius;
        public int cpsDisplayMode;
        public boolean coordsEnabled;
        public boolean coordsShowDirection;
        public boolean coordsShowX = true;
        public boolean coordsShowY = true;
        public boolean coordsShowZ = true;
        public boolean coordsShowBiome = true;
    public boolean coordsShowLight = false;
    public boolean coordsShowTime = false;
        public float coordsScale;
        public int coordsX;
        public int coordsY;
        public int coordsWidth;
        public int coordsRadius;
        public int coordsBackground;
        public int coordsText;
        public boolean effectsEnabled;
        public float effectsScale;
        public int effectsX;
        public int effectsY;
        public int effectsWidth;
        public int effectsRadius;
        public int effectsBackground;
        public int effectsText;
        public boolean effectsDurationBars;
        public boolean equipmentEnabled;
        public float equipmentScale;
        public int equipmentX;
        public int equipmentY;
        public int equipmentWidth;
        public int equipmentRadius;
        public int equipmentBackground;
        public int equipmentText;
        public int crosshairMode;
        public int crosshairSize;
        public int crosshairGap;
        public int crosshairThickness;
        public int crosshairColor;
        public boolean crosshairDot;
        public boolean crosshairOutline;
        public int crosshairOutlineThickness;
        public int crosshairOutlineColor;
        public int[] crosshairPixels;
        public int crosshairBrushColor;
        public boolean customBlockOutline;
        public int blockOutlineColor;

        static ServerProfile from(HudFabricConfig config) {
            ServerProfile profile = new ServerProfile();
            profile.moduleSettings = captureModules(config);
            profile.scoreboardMode = config.scoreboardMode;
            profile.scoreboardScale = config.scoreboardScale;
            profile.scoreboardX = config.scoreboardX;
            profile.scoreboardY = config.scoreboardY;
            profile.scoreboardWidth = config.scoreboardWidth;
            profile.scoreboardMaxRows = config.scoreboardMaxRows;
            profile.scoreboardRadius = config.scoreboardRadius;
            profile.scoreboardBackground = config.scoreboardBackground;
            profile.scoreboardAccent = config.scoreboardAccent;
            profile.scoreboardText = config.scoreboardText;
            profile.scoreboardTitle = config.scoreboardTitle;
            profile.scoreboardServerColors = config.scoreboardServerColors;
            profile.statsEnabled = config.statsEnabled;
            profile.statsDisplayMode = config.statsDisplayMode;
            profile.statsScale = config.statsScale;
            profile.statsX = config.statsX;
            profile.statsY = config.statsY;
            profile.statsBackground = config.statsBackground;
            profile.statsText = config.statsText;
            profile.statsRadius = config.statsRadius;
            profile.cpsDisplayMode = config.cpsDisplayMode;
            profile.coordsEnabled = config.coordsEnabled;
            profile.coordsShowDirection = config.coordsShowDirection;
            profile.coordsShowX = config.coordsShowX;
            profile.coordsShowY = config.coordsShowY;
            profile.coordsShowZ = config.coordsShowZ;
            profile.coordsShowBiome = config.coordsShowBiome;
            profile.coordsShowLight = config.coordsShowLight;
            profile.coordsShowTime = config.coordsShowTime;
            profile.coordsScale = config.coordsScale;
            profile.coordsX = config.coordsX;
            profile.coordsY = config.coordsY;
            profile.coordsWidth = config.coordsWidth;
            profile.coordsRadius = config.coordsRadius;
            profile.coordsBackground = config.coordsBackground;
            profile.coordsText = config.coordsText;
            profile.effectsEnabled = config.effectsEnabled;
            profile.effectsScale = config.effectsScale;
            profile.effectsX = config.effectsX;
            profile.effectsY = config.effectsY;
            profile.effectsWidth = config.effectsWidth;
            profile.effectsRadius = config.effectsRadius;
            profile.effectsBackground = config.effectsBackground;
            profile.effectsText = config.effectsText;
            profile.effectsDurationBars = config.effectsDurationBars;
            profile.equipmentEnabled = config.equipmentEnabled;
            profile.equipmentScale = config.equipmentScale;
            profile.equipmentX = config.equipmentX;
            profile.equipmentY = config.equipmentY;
            profile.equipmentWidth = config.equipmentWidth;
            profile.equipmentRadius = config.equipmentRadius;
            profile.equipmentBackground = config.equipmentBackground;
            profile.equipmentText = config.equipmentText;
            profile.crosshairMode = config.crosshairMode;
            profile.crosshairSize = config.crosshairSize;
            profile.crosshairGap = config.crosshairGap;
            profile.crosshairThickness = config.crosshairThickness;
            profile.crosshairColor = config.crosshairColor;
            profile.crosshairDot = config.crosshairDot;
            profile.crosshairOutline = config.crosshairOutline;
            profile.crosshairOutlineThickness = config.crosshairOutlineThickness;
            profile.crosshairOutlineColor = config.crosshairOutlineColor;
            profile.crosshairPixels = config.crosshairPixels.clone();
            profile.crosshairBrushColor = config.crosshairBrushColor;
            profile.customBlockOutline = config.customBlockOutline;
            profile.blockOutlineColor = config.blockOutlineColor;
            return profile;
        }

        void applyTo(HudFabricConfig config) {
            if (scoreboardAccent == 0) scoreboardAccent = config.scoreboardAccent;
            if (coordsScale <= 0.0f) {
                coordsEnabled = config.coordsEnabled;
                coordsShowDirection = config.coordsShowDirection;
                coordsShowX = config.coordsShowX;
                coordsShowY = config.coordsShowY;
                coordsShowZ = config.coordsShowZ;
                coordsShowBiome = config.coordsShowBiome;
                coordsShowLight = config.coordsShowLight;
                coordsShowTime = config.coordsShowTime;
                coordsScale = config.coordsScale;
                coordsX = config.coordsX;
                coordsY = config.coordsY;
                coordsWidth = config.coordsWidth;
                coordsRadius = config.coordsRadius;
                coordsBackground = config.coordsBackground;
                coordsText = config.coordsText;
            }
            if (effectsScale <= 0.0f) {
                effectsEnabled = config.effectsEnabled;
                effectsScale = config.effectsScale;
                effectsX = config.effectsX;
                effectsY = config.effectsY;
                effectsWidth = config.effectsWidth;
                effectsRadius = config.effectsRadius;
                effectsBackground = config.effectsBackground;
                effectsText = config.effectsText;
            }
            if (equipmentScale <= 0.0f) {
                equipmentEnabled = config.equipmentEnabled;
                equipmentScale = config.equipmentScale;
                equipmentX = config.equipmentX;
                equipmentY = config.equipmentY;
                equipmentWidth = config.equipmentWidth;
                equipmentRadius = config.equipmentRadius;
                equipmentBackground = config.equipmentBackground;
                equipmentText = config.equipmentText;
            }
            if (crosshairOutlineThickness <= 0) {
                crosshairOutline = config.crosshairOutline;
                crosshairOutlineThickness = config.crosshairOutlineThickness;
                crosshairOutlineColor = config.crosshairOutlineColor;
            }
            config.scoreboardMode = scoreboardMode;
            config.scoreboardScale = scoreboardScale;
            config.scoreboardX = scoreboardX;
            config.scoreboardY = scoreboardY;
            config.scoreboardWidth = scoreboardWidth;
            config.scoreboardMaxRows = scoreboardMaxRows > 0 ? scoreboardMaxRows : config.scoreboardMaxRows;
            config.scoreboardRadius = scoreboardRadius;
            config.scoreboardBackground = scoreboardBackground;
            config.scoreboardAccent = scoreboardAccent;
            config.scoreboardText = scoreboardText;
            config.scoreboardTitle = scoreboardTitle;
            config.scoreboardServerColors = scoreboardServerColors;
            config.statsEnabled = statsEnabled;
            config.statsDisplayMode = statsDisplayMode;
            config.statsScale = statsScale;
            config.statsX = statsX;
            config.statsY = statsY;
            config.statsBackground = statsBackground;
            config.statsText = statsText;
            config.statsRadius = statsRadius;
            config.cpsDisplayMode = cpsDisplayMode;
            config.coordsEnabled = coordsEnabled;
            config.coordsShowDirection = coordsShowDirection;
            config.coordsShowX = coordsShowX;
            config.coordsShowY = coordsShowY;
            config.coordsShowZ = coordsShowZ;
            config.coordsShowBiome = coordsShowBiome;
            config.coordsShowLight = coordsShowLight;
            config.coordsShowTime = coordsShowTime;
            config.coordsScale = coordsScale;
            config.coordsX = coordsX;
            config.coordsY = coordsY;
            config.coordsWidth = coordsWidth;
            config.coordsRadius = coordsRadius;
            config.coordsBackground = coordsBackground;
            config.coordsText = coordsText;
            config.effectsEnabled = effectsEnabled;
            config.effectsScale = effectsScale;
            config.effectsX = effectsX;
            config.effectsY = effectsY;
            config.effectsWidth = effectsWidth;
            config.effectsRadius = effectsRadius;
            config.effectsBackground = effectsBackground;
            config.effectsText = effectsText;
            config.effectsDurationBars = effectsDurationBars;
            config.equipmentEnabled = equipmentEnabled;
            config.equipmentScale = equipmentScale;
            config.equipmentX = equipmentX;
            config.equipmentY = equipmentY;
            config.equipmentWidth = equipmentWidth;
            config.equipmentRadius = equipmentRadius;
            config.equipmentBackground = equipmentBackground;
            config.equipmentText = equipmentText;
            config.crosshairMode = crosshairMode;
            config.crosshairSize = crosshairSize;
            config.crosshairGap = crosshairGap;
            config.crosshairThickness = crosshairThickness;
            config.crosshairColor = crosshairColor;
            config.crosshairDot = crosshairDot;
            config.crosshairOutline = crosshairOutline;
            config.crosshairOutlineThickness = crosshairOutlineThickness;
            config.crosshairOutlineColor = crosshairOutlineColor;
            if (crosshairPixels != null && crosshairPixels.length == 17 * 17) config.crosshairPixels = crosshairPixels.clone();
            config.crosshairBrushColor = crosshairBrushColor != 0 ? crosshairBrushColor : config.crosshairBrushColor;
            // Apply the complete snapshot last, retaining compatibility with older profiles.
            restoreModules(config);
        }
    }
}

