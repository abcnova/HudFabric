package dev.nova.hudfabric.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.awt.Desktop;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Map;

/** Local settings backup file with settings, keybindings and profiles. Nothing is uploaded or transmitted. */
public final class HudFabricSettingsFile {
    private static final Path FOLDER = FabricLoader.getInstance().getConfigDir().resolve("hudfabric").resolve("exports");
    private static final long MAX_BYTES = 2_000_000;

    private HudFabricSettingsFile() { }

    /** A checked file, ready to be applied. */
    public record Backup(String settingsJson, Map<String, String> profiles, Map<String, String> moduleProfiles, String activeProfile) {
        public int profileCount() { return profiles.size() + moduleProfiles.size(); }
    }

    public static Path exportDirectory() {
        try { Files.createDirectories(FOLDER); } catch (IOException ignored) { }
        return FOLDER;
    }

    public static String suggestedName() {
        return "hudfabric-" + java.time.LocalDate.now() + ".json";
    }

    /** Writes next to the target first, so a failure never leaves half a file or replaces the old one. */
    public static void writeTo(Path target, String json) throws IOException {
        Path folder = target.toAbsolutePath().getParent();
        if (folder == null || !Files.isDirectory(folder)) throw new IOException("The chosen folder does not exist.");
        Path temporary = Files.createTempFile(folder, ".hudfabric-", ".tmp");
        try {
            Files.writeString(temporary, json, StandardCharsets.UTF_8);
            try {
                Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    public static String readFrom(Path source) throws IOException {
        if (!Files.isRegularFile(source) || Files.size(source) > MAX_BYTES) throw new IllegalArgumentException("Settings file is missing or too large.");
        return Files.readString(source, StandardCharsets.UTF_8);
    }

    /** Checks the whole file without changing anything. Files from earlier versions only contain settings. */
    public static Backup parse(String json, HudFabricConfig current) {
        JsonObject root;
        try { root = JsonParser.parseString(json).getAsJsonObject(); }
        catch (RuntimeException exception) { throw new IllegalArgumentException("Not a HudFabric settings file.", exception); }
        if (!root.has("settings")) throw new IllegalArgumentException("Not a HudFabric settings file.");
        JsonObject settings = root.deepCopy();
        settings.remove("profiles");
        String settingsJson = settings.toString();
        HudFabricShareCode.validate(HudFabricShareCode.codeFromJson(settingsJson), current);
        Map<String, String> full = new LinkedHashMap<>(), modules = new LinkedHashMap<>();
        String active = "";
        if (root.has("profiles") && root.get("profiles").isJsonObject()) {
            JsonObject profiles = root.getAsJsonObject("profiles");
            for (Map.Entry<String, JsonElement> entry : object(profiles, "full").entrySet()) {
                String code = entry.getValue().getAsString();
                HudFabricShareCode.validate(code, current);
                full.put(HudFabricProfiles.checkName(entry.getKey()), code);
            }
            for (Map.Entry<String, JsonElement> entry : object(profiles, "modules").entrySet()) {
                HudFabricModuleProfiles.check(entry.getKey(), entry.getValue().getAsString());
                modules.put(entry.getKey(), entry.getValue().getAsString());
            }
            if (profiles.has("active") && full.containsKey(profiles.get("active").getAsString())) active = profiles.get("active").getAsString();
        }
        return new Backup(settingsJson, full, modules, active);
    }

    private static JsonObject object(JsonObject parent, String name) {
        return parent.has(name) && parent.get(name).isJsonObject() ? parent.getAsJsonObject(name) : new JsonObject();
    }

    public static String withProfiles(String settingsJson, HudFabricConfig config) {
        JsonObject root = JsonParser.parseString(settingsJson).getAsJsonObject();
        JsonObject profiles = new JsonObject(), full = new JsonObject(), modules = new JsonObject();
        config.namedProfiles.forEach(full::addProperty);
        config.namedModuleProfiles.forEach(modules::addProperty);
        profiles.add("full", full);
        profiles.add("modules", modules);
        profiles.addProperty("active", config.activeProfileName == null ? "" : config.activeProfileName);
        root.add("profiles", profiles);
        return new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(root);
    }

    /** Copy of the current settings before an import replaces them. */
    public static void backupCurrent() throws IOException {
        Path config = FabricLoader.getInstance().getConfigDir().resolve("hudfabric.json");
        if (!Files.isRegularFile(config)) return;
        Path folder = FabricLoader.getInstance().getConfigDir().resolve("hudfabric").resolve("backups");
        Files.createDirectories(folder);
        String stamp = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
        Files.copy(config, folder.resolve("hudfabric-before-import-" + stamp + ".json"), StandardCopyOption.REPLACE_EXISTING);
    }

    public static void openExportDirectory() throws IOException {
        Path folder = exportDirectory();
        if (!Desktop.isDesktopSupported() || !Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
            throw new IOException("Opening folders is not supported on this device.");
        }
        Desktop.getDesktop().open(folder.toFile());
    }
}
