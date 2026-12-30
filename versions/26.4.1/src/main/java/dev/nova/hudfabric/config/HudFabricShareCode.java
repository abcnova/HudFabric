package dev.nova.hudfabric.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

/** Encodes shareable HUD preferences without including server addresses or profiles. */
public final class HudFabricShareCode {
    private static final String PREFIX = "HUDFABRIC1:";
    private static final int MAX_CODE_LENGTH = 64_000;
    private static final Gson GSON = new GsonBuilder().create();

    private HudFabricShareCode() { }

    public static String encode(HudFabricConfig config, Map<String, String> keybindings) {
        return PREFIX + Base64.getUrlEncoder().withoutPadding()
                .encodeToString(encodeJson(config, keybindings).getBytes(StandardCharsets.UTF_8));
    }

    public static String encodeJson(HudFabricConfig config, Map<String, String> keybindings) {
        JsonObject root = new JsonObject();
        root.addProperty("schema", 1);
        JsonObject settings = GSON.toJsonTree(config).getAsJsonObject();
        settings.remove("serverProfiles");
        settings.remove("namedProfiles");
        settings.remove("namedModuleProfiles");
        settings.remove("activeProfileName");
        settings.remove("serverBindings");
        settings.remove("noteBoardText"); // Personal notes may contain private locations or addresses.
        root.add("settings", settings);
        root.add("keybindings", GSON.toJsonTree(keybindings));
        return new GsonBuilder().setPrettyPrinting().create().toJson(root);
    }

    public static Map<String, String> decodeJsonAndApply(String json, HudFabricConfig current) {
        if (json == null || json.length() > MAX_CODE_LENGTH) {
            throw new IllegalArgumentException("The settings file is too large or empty.");
        }
        return decodeAndApply(PREFIX + Base64.getUrlEncoder().withoutPadding()
                .encodeToString(json.getBytes(StandardCharsets.UTF_8)), current);
    }

    public static String jsonFromCode(String code) {
        if (code == null || !code.startsWith(PREFIX) || code.length() > MAX_CODE_LENGTH * 2) {
            throw new IllegalArgumentException("Invalid HudFabric code.");
        }
        return new String(Base64.getUrlDecoder().decode(code.substring(PREFIX.length())), StandardCharsets.UTF_8);
    }

    /** Local preset that omits server-specific profiles and personal note text. */
    public static String encodeLocalJson(HudFabricConfig config, String shareCode) {
        JsonObject share = JsonParser.parseString(jsonFromCode(shareCode)).getAsJsonObject();
        JsonObject root = new JsonObject();
        root.addProperty("schema", 1);
        JsonObject settings = GSON.toJsonTree(config).getAsJsonObject();
        settings.remove("serverProfiles");
        settings.remove("namedProfiles");
        settings.remove("namedModuleProfiles");
        settings.remove("activeProfileName");
        settings.remove("serverBindings");
        settings.remove("noteBoardText");
        root.add("settings", settings);
        root.add("keybindings", share.getAsJsonObject("keybindings").deepCopy());
        return new GsonBuilder().setPrettyPrinting().create().toJson(root);
    }

    public static Map<String, String> decodeLocalJsonAndApply(String json, HudFabricConfig current) {
        if (json == null || json.length() > MAX_CODE_LENGTH) throw new IllegalArgumentException("The settings file is too large or empty.");
        return decodeAndApply(codeFromJson(json), current);
    }

    public static String codeFromJson(String json) {
        if (json == null || json.length() > MAX_CODE_LENGTH) {
            throw new IllegalArgumentException("Invalid HudFabric JSON.");
        }
        return PREFIX + Base64.getUrlEncoder().withoutPadding()
                .encodeToString(json.getBytes(StandardCharsets.UTF_8));
    }

    public static Map<String, String> decodeAndApply(String code, HudFabricConfig current) {
        return decode(code, current, true);
    }

    /** Checks an import without changing settings, keybindings, or files. */
    public static Map<String, String> validate(String code, HudFabricConfig current) {
        return decode(code, current, false);
    }

    /** Settings of a code as a separate object, for previews. */
    public static HudFabricConfig preview(String code, HudFabricConfig current) {
        validate(code, current);
        JsonObject root = JsonParser.parseString(jsonFromCode(code.trim())).getAsJsonObject();
        HudFabricConfig result = GSON.fromJson(root.get("settings"), HudFabricConfig.class);
        return result.clamped();
    }

    private static Map<String, String> decode(String code, HudFabricConfig current, boolean apply) {
        String value = code == null ? "" : code.trim();
        if (!value.startsWith(PREFIX) || value.length() > MAX_CODE_LENGTH * 2) {
            throw new IllegalArgumentException("This is not a valid HudFabric share code.");
        }

        try {
            byte[] bytes = Base64.getUrlDecoder().decode(value.substring(PREFIX.length()));
            if (bytes.length > MAX_CODE_LENGTH) throw new IllegalArgumentException("Share code is too large.");
            String json = new String(bytes, StandardCharsets.UTF_8);
            rejectTooDeep(json);
            JsonObject root = JsonParser.parseString(json).getAsJsonObject();
            if (!root.has("schema") || root.get("schema").getAsInt() != 1
                    || !root.has("settings") || !root.get("settings").isJsonObject()) {
                throw new IllegalArgumentException("This HudFabric share code uses an unsupported format.");
            }

            HudFabricConfig imported = GSON.fromJson(root.get("settings"), HudFabricConfig.class);
            if (imported == null) throw new IllegalArgumentException("The share code contains no settings.");
            HudFabricConfig candidate = GSON.fromJson(GSON.toJson(current), HudFabricConfig.class);
            for (Field field : HudFabricConfig.class.getFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.getName().equals("serverProfiles")
                        || field.getName().equals("namedProfiles") || field.getName().equals("activeProfileName")
                        || field.getName().equals("namedModuleProfiles") || field.getName().equals("serverBindings")
                        || field.getName().equals("configVersion") || field.getName().equals("noteBoardText")) continue;
                if (!root.getAsJsonObject("settings").has(field.getName())) continue;
                Object next = field.get(imported);
                if (next instanceof Float number && !Float.isFinite(number)) {
                    throw new IllegalArgumentException("Settings contain a non-finite number.");
                }
                field.set(candidate, next instanceof int[] array ? array.clone() : next);
            }
            Map<String, String> keys = new LinkedHashMap<>();
            if (root.has("keybindings") && root.get("keybindings").isJsonObject()) {
                for (Map.Entry<String, com.google.gson.JsonElement> entry : root.getAsJsonObject("keybindings").entrySet()) {
                    if (entry.getValue().isJsonPrimitive() && entry.getValue().getAsJsonPrimitive().isString()
                            && (entry.getKey().equals("openEditor") || entry.getKey().equals("moveEditorButton")
                            || entry.getKey().equals("editNoteBoard") || entry.getKey().matches("toggle_(scoreboard|stats|coords|effects|equipment|cps|counters|notes|jump_reset)"))) {
                        String binding = entry.getValue().getAsString();
                        if (!binding.matches("key\\.(keyboard|mouse)\\.[a-z0-9._-]{1,40}")) {
                            throw new IllegalArgumentException("Settings contain an invalid keybinding.");
                        }
                        keys.put(entry.getKey(), binding);
                    }
                }
            }
            candidate.clamped();
            if (!apply) return keys;
            for (Field field : HudFabricConfig.class.getFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.getName().equals("serverProfiles")
                        || field.getName().equals("namedProfiles") || field.getName().equals("activeProfileName")
                        || field.getName().equals("namedModuleProfiles") || field.getName().equals("serverBindings")
                        || field.getName().equals("configVersion") || field.getName().equals("noteBoardText")) continue;
                Object next = field.get(candidate);
                field.set(current, next instanceof int[] array ? array.clone() : next);
            }
            current.save();
            return keys;
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (ReflectiveOperationException | RuntimeException e) {
            throw new IllegalArgumentException("Could not read this HudFabric share code.", e);
        }
    }

    private static void rejectTooDeep(String json) {
        int depth = 0;
        boolean inString = false;
        boolean escaped = false;
        for (int i = 0; i < json.length(); i++) {
            char ch = json.charAt(i);
            if (inString) {
                if (escaped) escaped = false;
                else if (ch == '\\') escaped = true;
                else if (ch == '"') inString = false;
            } else if (ch == '"') {
                inString = true;
            } else if (ch == '{' || ch == '[') {
                if (++depth > 24) throw new IllegalArgumentException("Settings JSON is too deeply nested.");
            } else if ((ch == '}' || ch == ']') && --depth < 0) {
                throw new IllegalArgumentException("Settings JSON is malformed.");
            }
        }
        if (inString || depth != 0) throw new IllegalArgumentException("Settings JSON is malformed.");
    }
}
