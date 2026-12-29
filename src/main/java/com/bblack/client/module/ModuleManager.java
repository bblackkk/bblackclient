package com.bblack.client.module;

import com.bblack.client.config.Config;
import com.bblack.client.module.implementations.*;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public final class ModuleManager {
    public static final Logger LOG = LoggerFactory.getLogger("bblackclient");
    public static final List<Module> MODULES = new ArrayList<>();
    private static final Set<Module> held = new HashSet<>();

    public static void init() {
        Collections.addAll(MODULES,
            new ToggleSprint(), new Fullbright(), new Zoom(), new AutoRespawn(),
            new HudModule("FPS", "Kare hızı", 0, mc -> mc.getFps() + " FPS"),
            new HudModule("Coordinates", "XYZ konumu", 1, mc -> String.format("XYZ %.1f %.1f %.1f",
                    mc.player.getX(), mc.player.getY(), mc.player.getZ())),
            new HudModule("Direction", "Baktığın yön", 2, mc -> mc.player.getDirection().getName().toUpperCase(Locale.ROOT)),
            new HudModule("Clock", "Gerçek saat", 3, mc -> LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))),
            new HudModule("Ping", "Sunucu gecikmesi", 4, mc -> {
                var info = mc.getConnection() == null ? null : mc.getConnection().getPlayerInfo(mc.player.getUUID());
                return info == null ? "Ping -" : info.getLatency() + " ms";
            }));
    }

    public static void tick(Minecraft mc) {
        for (Module m : MODULES) {
            boolean down = m.key >= 0 && mc.screen == null && InputConstants.isKeyDown(mc.getWindow(), m.key);
            if (down && held.add(m)) { m.setEnabled(!m.enabled); Config.save(); }
            if (!down) held.remove(m);
            if (!m.enabled || mc.player == null) continue;
            try { m.tick(mc); }
            catch (Exception e) { LOG.error("Module failed: {}", m.name, e); m.setEnabled(false); }
        }
    }

    public static void shutdown() {
        for (Module m : MODULES) if (!m.persistent()) m.setEnabled(false);
    }
}
