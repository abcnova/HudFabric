package dev.nova.hudfabric.config;

import dev.nova.hudfabric.HudFabricClient;
import java.util.ArrayList;
import java.util.List;

/** Local named layouts; stored codes contain no server profile or note text. */
public final class HudFabricProfiles {
    private static final int MAX_PROFILES = 32;
    private static String editingName = "";
    private static String undoCode, undoActive;
    private static boolean suspended;

    /** Keeps the active profile equal to the current HUD; called on every save. */
    static void syncActive(HudFabricConfig config) {
        if (suspended || config != HudFabricClient.config || config.activeProfileName == null || !config.namedProfiles.containsKey(config.activeProfileName)) return;
        try { config.namedProfiles.put(config.activeProfileName, HudFabricClient.exportSettingsShareCode()); }
        catch (RuntimeException ignored) { } // key bindings are not ready during the very first load
    }

    /** Applies settings without writing them into the profile that is being left. */
    static void quietly(Runnable action) {
        boolean before = suspended;
        suspended = true;
        try { action.run(); } finally { suspended = before; }
    }

    public static String checkName(String name) { return validName(name); }

    /** Starting points for a new profile. */
    public enum Template {
        CURRENT, STANDARD, PVP, BUILD, MINIMAL;

        public HudFabricConfig config(int width, int height) {
            if (this == CURRENT) return HudFabricClient.config;
            HudFabricConfig c = new HudFabricConfig();
            int right = Math.max(150, width - 158);
            c.statsX = 8; c.statsY = 8;
            c.scoreboardX = right; c.scoreboardWidth = 150; c.scoreboardY = Math.max(8, height / 2 - 40);
            c.effectsX = right; c.effectsY = 8; c.effectsScale = 1; c.effectsDurationBars = true;
            c.equipmentX = right; c.equipmentScale = 1; c.equipmentY = Math.max(8, height - 108);
            c.coordsX = 8; c.coordsY = 44;
            c.cpsX = 96; c.cpsY = 8;
            c.inventoryCountersX = 8;
            switch (this) {
                case PVP -> {
                    c.coordsEnabled = false;
                    c.cpsShowKeystrokes = true; c.cpsX = 8; c.cpsY = 46; c.cpsWidth = 110;
                    c.inventoryCountersEnabled = true; c.inventoryCountersY = 142;
                    c.equipmentMode = 1; c.equipmentDurabilityDisplay = 2; c.equipmentBreakWarningEnabled = true;
                    c.jumpResetEnabled = true; c.crosshairColor = 0xFF66E3FF;
                }
                case BUILD -> {
                    c.cpsEnabled = false;
                    c.coordsShowDirection = c.coordsShowLight = c.coordsShowTime = true; c.coordsWidth = 130;
                    c.customBlockOutline = true; c.blockOutlineColor = 0xFF66E3FF;
                }
                case MINIMAL -> {
                    c.cpsEnabled = c.effectsEnabled = c.equipmentEnabled = false;
                    c.hideVanillaEffects = false;
                    c.scoreboardMode = HudFabricConfig.SCOREBOARD_VANILLA; c.hideVanillaScoreboard = false;
                    c.statsDisplayMode = 1; c.coordsShowBiome = false;
                    c.statsBackground = c.coordsBackground = 0x40101218;
                    c.crosshairMode = HudFabricConfig.CROSSHAIR_VANILLA; c.customCrosshair = false; c.hideVanillaCrosshair = false;
                }
                default -> { }
            }
            return c.clamped();
        }
    }

    public static void create(String name, Template template, int width, int height) {
        String clean = validName(name);
        HudFabricConfig config = HudFabricClient.config;
        if (config.namedProfiles.containsKey(clean) || config.namedProfiles.size() >= MAX_PROFILES) throw new IllegalArgumentException("Cannot create this HUD profile.");
        String current = HudFabricClient.exportSettingsShareCode();
        // A template only changes the HUD; the player's keys stay as they are.
        String code = template == Template.CURRENT ? current : HudFabricShareCode.encode(template.config(width, height), HudFabricShareCode.validate(current, config));
        config.namedProfiles.put(clean, code);
        if (template == Template.CURRENT) config.activeProfileName = clean;
        config.save();
    }

    public static HudFabricConfig preview(String name) {
        String code = HudFabricClient.config.namedProfiles.get(name);
        if (code == null) throw new IllegalArgumentException("HUD profile does not exist.");
        return HudFabricShareCode.preview(code, HudFabricClient.config);
    }

    /** True when the HUD was changed since the active profile was saved or loaded. */
    public static boolean modified() { return false; } // the active profile saves itself

    /** Restores a settings backup: settings and keys first, then the profiles from the file. */
    public static void restore(HudFabricSettingsFile.Backup backup) {
        HudFabricConfig config = HudFabricClient.config;
        rememberUndo();
        quietly(() -> {
            HudFabricClient.importSettingsLocalJson(backup.settingsJson());
            config.namedProfiles.putAll(backup.profiles());
            config.namedModuleProfiles.putAll(backup.moduleProfiles());
            config.activeProfileName = backup.activeProfile();
        });
        config.save();
    }

    public static void rememberUndo() { undoCode = HudFabricClient.exportSettingsShareCode(); undoActive = activeName(); }
    public static boolean canUndo() { return undoCode != null; }

    public static void undo() {
        if (undoCode == null) return;
        String code = undoCode;
        quietly(() -> HudFabricClient.importSettingsShareCode(code));
        HudFabricClient.config.activeProfileName = HudFabricClient.config.namedProfiles.containsKey(undoActive) ? undoActive : "";
        undoCode = null;
        HudFabricClient.config.save();
    }

    public static boolean isBoundHere(String name) { return name.equals(HudFabricClient.config.serverBindings.get(HudFabricClient.activeServerKey())); }

    public static void bindHere(String name) {
        String key = HudFabricClient.activeServerKey();
        if (key.isBlank()) return;
        if (name == null) HudFabricClient.config.serverBindings.remove(key); else HudFabricClient.config.serverBindings.put(key, validName(name));
        HudFabricClient.config.save();
    }

    /** Called after joining; a missing or broken profile is ignored. */
    public static void loadBound(String key) {
        String name = HudFabricClient.config.serverBindings.get(key);
        if (name == null || !HudFabricClient.config.namedProfiles.containsKey(name) || isEditing()) return;
        try { load(name); } catch (IllegalArgumentException ignored) { }
    }

    public static String freeName(String base, List<String> taken) {
        String start = base.replaceFirst(" \\d+$", "");
        if (start.length() > 28) start = start.substring(0, 28).trim();
        for (int i = 1; ; i++) {
            String name = start + " " + i;
            if (taken.stream().noneMatch(name::equalsIgnoreCase)) return name;
        }
    }

    private HudFabricProfiles() { }

    public static String activeName() { return HudFabricClient.config.activeProfileName; }
    public static boolean isEditing() { return !editingName.isEmpty(); }

    /** Loads a profile into the normal settings editor and commits it back when the editor closes. */
    public static void beginEditing(String name) {
        String clean = validName(name);
        load(clean);
        editingName = clean;
    }

    public static void finishEditing() {
        if (editingName.isEmpty()) return;
        String name = editingName;
        editingName = "";
        save(name);
    }

    public static List<String> names() {
        List<String> result = new ArrayList<>(HudFabricClient.config.namedProfiles.keySet());
        result.sort(String.CASE_INSENSITIVE_ORDER);
        String active = HudFabricClient.config.activeProfileName;
        if (active != null && result.remove(active)) result.add(0, active);
        return List.copyOf(result);
    }

    public static void save(String name) {
        String clean = validName(name);
        HudFabricConfig config = HudFabricClient.config;
        if (!config.namedProfiles.containsKey(clean) && config.namedProfiles.size() >= MAX_PROFILES) {
            throw new IllegalArgumentException("Too many HUD profiles.");
        }
        config.namedProfiles.put(clean, HudFabricClient.exportSettingsShareCode());
        config.activeProfileName = clean;
        config.save();
    }

    public static void load(String name) {
        String clean = validName(name);
        String code = HudFabricClient.config.namedProfiles.get(clean);
        if (code == null) throw new IllegalArgumentException("HUD profile does not exist.");
        rememberUndo();
        syncActive(HudFabricClient.config);
        quietly(() -> HudFabricClient.importSettingsShareCode(code));
        HudFabricClient.config.activeProfileName = clean;
        HudFabricClient.config.save();
    }

    public static void duplicate(String source, String name) {
        String existing = validName(source);
        String clean = validName(name);
        HudFabricConfig config = HudFabricClient.config;
        if (!config.namedProfiles.containsKey(existing) || config.namedProfiles.containsKey(clean)
                || config.namedProfiles.size() >= MAX_PROFILES) {
            throw new IllegalArgumentException("Cannot duplicate this HUD profile.");
        }
        config.namedProfiles.put(clean, config.namedProfiles.get(existing));
        config.save();
    }

    public static void rename(String source, String name) {
        String existing = validName(source);
        String clean = validName(name);
        HudFabricConfig config = HudFabricClient.config;
        if (!config.namedProfiles.containsKey(existing) ||
                (!existing.equals(clean) && config.namedProfiles.containsKey(clean))) {
            throw new IllegalArgumentException("Cannot rename this HUD profile.");
        }
        if (existing.equals(clean)) return;
        String code = config.namedProfiles.remove(existing);
        config.namedProfiles.put(clean, code);
        if (existing.equals(config.activeProfileName)) config.activeProfileName = clean;
        config.serverBindings.replaceAll((server, bound) -> bound.equals(existing) ? clean : bound);
        config.save();
    }

    public static void delete(String name) {
        if (HudFabricClient.config.namedProfiles.remove(validName(name)) == null) {
            throw new IllegalArgumentException("HUD profile does not exist.");
        }
        if (name.equals(HudFabricClient.config.activeProfileName)) HudFabricClient.config.activeProfileName = "";
        HudFabricClient.config.serverBindings.values().removeIf(name::equals);
        HudFabricClient.config.save();
    }

    private static String validName(String name) {
        String clean = name == null ? "" : name.trim();
        if (!clean.matches("[\\p{L}\\p{N} _-]{1,32}")) {
            throw new IllegalArgumentException("Profile name must contain 1–32 letters, numbers, spaces, _ or -.");
        }
        return clean;
    }
}
