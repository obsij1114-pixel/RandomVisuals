package me.randomvisuals;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public final class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("randomvisuals.json");
    /** Vanilla settings as they were before a module changed them. */
    public static JsonObject backup = new JsonObject();

    public static void load() {
        if (!Files.exists(FILE)) return;
        try {
            JsonObject root = JsonParser.parseString(Files.readString(FILE)).getAsJsonObject();
            if (root.has("_backup")) backup = root.getAsJsonObject("_backup");
            if (root.has("_themeHud")) Theme.hud = root.get("_themeHud").getAsInt();
            if (root.has("_themeGui")) Theme.gui = root.get("_themeGui").getAsInt();
            if (root.has("_themePvp")) Theme.pvp = root.get("_themePvp").getAsInt();
            for (int i = 0; i < Commands.SLOTS; i++) {
                if (!root.has("_command" + i)) continue;
                Commands.TEXT[i] = root.get("_command" + i).getAsString();
                Commands.KEY[i] = root.get("_commandKey" + i).getAsInt();
            }
            for (Module m : Module.ALL) {
                if (!root.has(m.name)) continue;
                JsonObject o = root.getAsJsonObject(m.name);
                m.enabled = o.get("enabled").getAsBoolean();
                m.bind = o.get("bind").getAsInt();
                m.x = o.get("x").getAsInt();
                m.y = o.get("y").getAsInt();
                m.scale = o.get("scale").getAsFloat();
                if (o.has("mode")) m.mode = o.get("mode").getAsInt();
            }
        } catch (Exception e) {
            System.err.println("[RandomVisuals] config load failed: " + e);
        }
    }

    public static void save() {
        JsonObject root = new JsonObject();
        root.add("_backup", backup);
        root.addProperty("_themeHud", Theme.hud);
        root.addProperty("_themeGui", Theme.gui);
        root.addProperty("_themePvp", Theme.pvp);
        for (Module m : Module.ALL) {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", m.enabled);
            o.addProperty("bind", m.bind);
            o.addProperty("x", m.x);
            o.addProperty("y", m.y);
            o.addProperty("scale", m.scale);
            o.addProperty("mode", m.mode);
            root.add(m.name, o);
        }
        for (int i = 0; i < Commands.SLOTS; i++) {
            root.addProperty("_command" + i, Commands.TEXT[i]);
            root.addProperty("_commandKey" + i, Commands.KEY[i]);
        }
        try {
            Files.writeString(FILE, root.toString());
        } catch (Exception e) {
            System.err.println("[RandomVisuals] config save failed: " + e);
        }
    }
}
