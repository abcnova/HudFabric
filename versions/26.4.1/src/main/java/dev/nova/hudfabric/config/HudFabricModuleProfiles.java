package dev.nova.hudfabric.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.nova.hudfabric.HudFabricClient;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/** Independent, local snapshots for one HUD module at a time. */
public final class HudFabricModuleProfiles {
    private static final Gson GSON = new GsonBuilder().create();
    private static final int MAX_PROFILES_PER_MODULE = 24;
    private static final int MAX_PROFILE_SIZE = 24_000;
    private static final List<String> MODULES = List.of("scoreboard", "stats", "coords", "effects", "equipment", "cps", "inventory_counters", "note_board", "crosshair", "jump_reset", "block_outline", "reference_image");

    private HudFabricModuleProfiles() { }

    public static List<String> modules() { return MODULES; }

    public static List<String> names(String module) {
        requireModule(module);
        String prefix = module + "::";
        List<String> result = new ArrayList<>();
        HudFabricClient.config.namedModuleProfiles.keySet().stream().filter(k -> k.startsWith(prefix))
                .map(k -> k.substring(prefix.length())).sorted(String.CASE_INSENSITIVE_ORDER).forEach(result::add);
        return List.copyOf(result);
    }

    public static void save(String module, String name, boolean includeLayout) {
        String clean = validName(name);
        requireModule(module);
        String key = key(module, clean);
        var profiles = HudFabricClient.config.namedModuleProfiles;
        if (!profiles.containsKey(key) && names(module).size() >= MAX_PROFILES_PER_MODULE) throw new IllegalArgumentException("Too many profiles for this module.");
        HudFabricConfig config = HudFabricClient.config;
        JsonObject source = GSON.toJsonTree(config).getAsJsonObject();
        JsonObject settings = new JsonObject();
        for (Field field : HudFabricConfig.class.getFields()) {
            if (matches(module, field.getName(), includeLayout) && source.has(field.getName())) settings.add(field.getName(), source.get(field.getName()).deepCopy());
        }
        JsonObject profile = new JsonObject();
        profile.addProperty("schema", 1);
        profile.addProperty("module", module);
        profile.addProperty("layout", includeLayout);
        profile.add("settings", settings);
        String data = GSON.toJson(profile);
        if (data.length() > MAX_PROFILE_SIZE) throw new IllegalArgumentException("This module profile is too large.");
        profiles.put(key, data);
        config.save();
    }

    /** The current HUD with this module profile applied, without changing anything. */
    public static HudFabricConfig preview(String module, String name) { return candidate(module, name); }

    public static boolean hasLayout(String module, String name) {
        try { return read(module, name).get("layout").getAsBoolean(); }
        catch (IllegalArgumentException e) { return true; }
    }

    /** Checks a stored module profile from an import file, e.g. "stats::My layout". */
    public static void check(String key, String raw) {
        int split = key == null ? -1 : key.indexOf("::");
        if (split < 1) throw new IllegalArgumentException("Invalid module profile name.");
        parse(key.substring(0, split), validName(key.substring(split + 2)), raw);
    }

    private static JsonObject read(String module, String name) {
        requireModule(module);
        return parse(module, name, HudFabricClient.config.namedModuleProfiles.get(key(module, validName(name))));
    }

    private static JsonObject parse(String module, String name, String raw) {
        requireModule(module);
        if (raw == null || raw.length() > MAX_PROFILE_SIZE) throw new IllegalArgumentException("Module profile does not exist or is invalid.");
        try {
            JsonObject profile = JsonParser.parseString(raw).getAsJsonObject();
            if (!profile.has("schema") || profile.get("schema").getAsInt() != 1 || !profile.has("module")
                    || !module.equals(profile.get("module").getAsString()) || !profile.has("layout")
                    || !profile.has("settings") || !profile.get("settings").isJsonObject()) throw new IllegalArgumentException("Invalid module profile.");
            profile.get("layout").getAsBoolean();
            return profile;
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Could not load this module profile.", e);
        }
    }

    private static HudFabricConfig candidate(String module, String name) {
        JsonObject profile = read(module, name);
        try {
            boolean layout = profile.get("layout").getAsBoolean();
            JsonObject settings = profile.getAsJsonObject("settings");
            HudFabricConfig candidate = GSON.fromJson(GSON.toJson(HudFabricClient.config), HudFabricConfig.class);
            for (String fieldName : settings.keySet()) {
                Field field = HudFabricConfig.class.getField(fieldName);
                if (Modifier.isStatic(field.getModifiers()) || !matches(module, fieldName, layout)) throw new IllegalArgumentException("Profile contains an unrelated setting.");
                Type type = field.getGenericType();
                Object value = GSON.fromJson(settings.get(fieldName), type);
                if (value instanceof Float number && !Float.isFinite(number)) throw new IllegalArgumentException("Profile contains an invalid number.");
                field.set(candidate, value);
            }
            return candidate.clamped();
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (ReflectiveOperationException | RuntimeException e) {
            throw new IllegalArgumentException("Could not load this module profile.", e);
        }
    }

    public static void load(String module, String name) {
        HudFabricConfig candidate = candidate(module, name), config = HudFabricClient.config;
        boolean layout = hasLayout(module, name);
        try {
            for (Field field : HudFabricConfig.class.getFields()) {
                if (matches(module, field.getName(), layout)) {
                    Object value = field.get(candidate);
                    field.set(config, value instanceof int[] array ? array.clone() : value);
                }
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalArgumentException("Could not load this module profile.", e);
        }
        config.save();
    }

    public static void duplicate(String module, String sourceName, String name) {
        String source = validName(sourceName), clean = validName(name);
        requireModule(module);
        var profiles = HudFabricClient.config.namedModuleProfiles;
        String sourceKey = key(module, source), targetKey = key(module, clean);
        if (!profiles.containsKey(sourceKey) || profiles.containsKey(targetKey) || names(module).size() >= MAX_PROFILES_PER_MODULE) throw new IllegalArgumentException("Cannot duplicate this module profile.");
        profiles.put(targetKey, profiles.get(sourceKey));
        HudFabricClient.config.save();
    }

    public static void rename(String module, String sourceName, String name) {
        String source = validName(sourceName), clean = validName(name);
        requireModule(module);
        var profiles = HudFabricClient.config.namedModuleProfiles;
        String sourceKey = key(module, source), targetKey = key(module, clean);
        if (!profiles.containsKey(sourceKey) || (!source.equals(clean) && profiles.containsKey(targetKey))) throw new IllegalArgumentException("Cannot rename this module profile.");
        if (!source.equals(clean)) profiles.put(targetKey, profiles.remove(sourceKey));
        HudFabricClient.config.save();
    }

    public static void delete(String module, String name) {
        requireModule(module);
        if (HudFabricClient.config.namedModuleProfiles.remove(key(module, validName(name))) == null) throw new IllegalArgumentException("Module profile does not exist.");
        HudFabricClient.config.save();
    }

    private static boolean matches(String module, String name, boolean includeLayout) {
        if (name.equals("noteBoardText") || name.equals("serverProfiles") || name.equals("namedProfiles") || name.equals("namedModuleProfiles") || name.equals("serverBindings") || name.equals("activeProfileName") || name.equals("configVersion")) return false;
        boolean belongs = switch (module) {
            case "scoreboard" -> name.startsWith("scoreboard") || name.equals("hideVanillaScoreboard");
            case "stats" -> name.startsWith("stats");
            case "coords" -> name.startsWith("coords");
            case "effects" -> name.startsWith("effects") || name.equals("hideVanillaEffects");
            case "equipment" -> name.startsWith("equipment");
            case "cps" -> name.startsWith("cps");
            case "inventory_counters" -> name.startsWith("inventoryCounters");
            case "note_board" -> name.startsWith("noteBoard");
            case "crosshair" -> name.startsWith("crosshair") || name.equals("customCrosshair") || name.equals("hideVanillaCrosshair");
            case "jump_reset" -> name.startsWith("jumpReset");
            case "block_outline" -> name.equals("customBlockOutline") || name.equals("blockOutlineColor");
            case "reference_image" -> name.startsWith("referenceImage");
            default -> false;
        };
        return belongs && (includeLayout || !isLayoutField(name));
    }

    private static boolean isLayoutField(String name) {
        return name.matches(".*(X|Y|Width|Scale|SlotX|SlotY|HotbarX|HotbarY)$");
    }

    private static String key(String module, String name) { return module + "::" + name; }

    private static void requireModule(String module) {
        if (!MODULES.contains(module)) throw new IllegalArgumentException("Unknown HUD module.");
    }

    private static String validName(String name) {
        String clean = name == null ? "" : name.trim();
        if (!clean.matches("[\\p{L}\\p{N} _-]{1,32}")) throw new IllegalArgumentException("Profile name must contain 1–32 letters, numbers, spaces, _ or -.");
        return clean;
    }
}
