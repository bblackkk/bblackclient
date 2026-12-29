package com.bblack.client.config;

import com.bblack.client.module.Module;
import com.bblack.client.module.ModuleManager;
import com.bblack.client.module.implementations.HudModule;
import com.google.gson.*;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.*;

public final class Config {
    public static boolean animations = true;
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("bblack-client.json");

    public static void load() {
        if (!Files.exists(FILE)) return;
        try {
            JsonObject root = JsonParser.parseString(Files.readString(FILE)).getAsJsonObject();
            if (root.has("animations")) animations = root.get("animations").getAsBoolean();
            for (Module m : ModuleManager.MODULES) {
                JsonObject o = root.getAsJsonObject(m.name);
                if (o == null) continue;
                m.key = o.get("key").getAsInt();
                if (m instanceof HudModule h) { h.x = o.get("x").getAsInt(); h.y = o.get("y").getAsInt(); }
                m.setEnabled(o.get("enabled").getAsBoolean());
            }
        } catch (Exception e) {
            ModuleManager.LOG.error("Ayar dosyası okunamadı: {}", FILE, e);
        }
    }

    public static void save() {
        JsonObject root = new JsonObject();
        root.addProperty("animations", animations);
        for (Module m : ModuleManager.MODULES) {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", m.enabled && m.persistent());
            o.addProperty("key", m.key);
            if (m instanceof HudModule h) { o.addProperty("x", h.x); o.addProperty("y", h.y); }
            root.add(m.name, o);
        }
        try { Files.writeString(FILE, new GsonBuilder().setPrettyPrinting().create().toJson(root)); }
        catch (Exception e) { ModuleManager.LOG.error("Ayarlar kaydedilemedi: {}", FILE, e); }
    }
}
