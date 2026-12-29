package com.bblack.client.hud;

import com.bblack.client.module.Module;
import com.bblack.client.module.ModuleManager;
import com.bblack.client.module.implementations.HudModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public final class Hud {
    public static int width(HudModule h) {
        Minecraft mc = Minecraft.getInstance();
        return mc.font.width(h.text.apply(mc)) + 10;
    }

    public static void render(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        for (Module m : ModuleManager.MODULES) {
            if (!(m instanceof HudModule h) || !h.enabled) continue;
            try {
                g.fill(h.x, h.y, h.x + width(h), h.y + 15, 0xA00A0A1E);
                g.fill(h.x, h.y, h.x + 2, h.y + 15, 0xFF9D6CFF);
                g.drawString(mc.font, h.text.apply(mc), h.x + 6, h.y + 4, 0xFFDCEFFF);
            } catch (Exception e) {
                ModuleManager.LOG.error("HUD failed: {}", h.name, e);
                h.setEnabled(false);
            }
        }
    }
}
