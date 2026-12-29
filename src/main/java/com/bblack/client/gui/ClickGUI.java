package com.bblack.client.gui;

import com.bblack.client.config.Config;
import com.bblack.client.gui.animations.StarField;
import com.bblack.client.hud.Hud;
import com.bblack.client.module.*;
import com.bblack.client.module.Module;
import com.bblack.client.module.implementations.HudModule;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class ClickGUI extends Screen {
    private final StarField stars = new StarField();
    private final long opened = System.currentTimeMillis();
    private Category category = Category.HUD;
    private Module selected;
    private HudModule dragging;
    private boolean binding;
    private int dragX, dragY;

    public ClickGUI() { super(Component.literal("BBLACK CLIENT")); }

    private int left() { return (width - 400) / 2; }
    private int top() { return (height - 220) / 2; }

    @Override public void renderBackground(GuiGraphics g, int mx, int my, float delta) {}

    @Override public void render(GuiGraphics g, int mx, int my, float delta) {
        stars.render(g, width, height, mx, my, Config.animations);
        float p = Config.animations ? Math.min(1, (System.currentTimeMillis() - opened) / 250f) : 1;
        int l = left(), t = top() + (int) ((1 - p) * (1 - p) * 30);
        card(g, l, t, 400, 220, 0xD00B0B1C, 0xFF6E4BD8);
        g.drawString(font, "✦ BBLACK CLIENT", l + 10, t + 9, 0xFFDCEFFF);
        int y = t + 30;
        for (Category c : Category.values()) {
            button(g, l + 8, y, 80, c.name(), c == category, mx, my);
            y += 22;
        }
        button(g, l + 8, t + 192, 80, "Animasyon: " + (Config.animations ? "✔" : "✖"), false, mx, my);
        y = t + 30;
        for (Module m : ModuleManager.MODULES) {
            if (m.category != category) continue;
            card(g, l + 96, y, 180, 30, over(mx, my, l + 96, y, 180, 30) ? 0xF0231A48 : 0xE014142E,
                    m == selected ? 0xFF9FD8FF : 0xFF33285F);
            g.drawString(font, m.name, l + 102, y + 5, 0xFFFFFFFF);
            g.drawString(font, m.description, l + 102, y + 17, 0xFF9A9AC0);
            g.drawString(font, m.enabled ? "AÇIK" : "KAPALI", l + 235, y + 5, m.enabled ? 0xFFB58CFF : 0xFF666680);
            y += 34;
        }
        if (selected != null) {
            g.drawString(font, "⚙ " + selected.name, l + 286, t + 34, 0xFF9FD8FF);
            String key = binding ? "Tuşa bas..." : "Tuş: " + keyName(selected.key);
            button(g, l + 284, t + 50, 108, key, binding, mx, my);
            g.drawString(font, "ESC: tuşu sil", l + 286, t + 74, 0xFF777799);
        }
        g.drawCenteredString(font, "HUD öğelerini panel dışından sürükle", width / 2, t + 226, 0xFF9A9AC0);
        Hud.render(g);
    }

    private String keyName(int key) {
        return key < 0 ? "Yok" : InputConstants.Type.KEYSYM.getOrCreate(key).getDisplayName().getString();
    }

    private static boolean over(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private void card(GuiGraphics g, int x, int y, int w, int h, int fill, int border) {
        g.fill(x + 2, y, x + w - 2, y + h, border);
        g.fill(x, y + 2, x + w, y + h - 2, border);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, fill);
    }

    private void button(GuiGraphics g, int x, int y, int w, String label, boolean active, int mx, int my) {
        card(g, x, y, w, 18, active ? 0xFF3A2570 : over(mx, my, x, y, w, 18) ? 0xFF231A48 : 0xFF121228, 0xFF4A3890);
        g.drawCenteredString(font, label, x + w / 2, y + 5, 0xFFDCEFFF);
    }

    @Override public boolean mouseClicked(MouseButtonEvent e, boolean doubled) {
        double mx = e.x(), my = e.y();
        int l = left(), t = top(), y = t + 30;
        if (e.button() != 0) return false;
        if (!over(mx, my, l, t, 400, 220)) {
            for (Module m : ModuleManager.MODULES)
                if (m instanceof HudModule h && h.enabled && minecraft.player != null
                        && over(mx, my, h.x, h.y, Hud.width(h), 15)) {
                    dragging = h; dragX = (int) mx - h.x; dragY = (int) my - h.y;
                    return true;
                }
            return false;
        }
        for (Category c : Category.values()) {
            if (over(mx, my, l + 8, y, 80, 18)) { category = c; selected = null; binding = false; return true; }
            y += 22;
        }
        if (over(mx, my, l + 8, t + 192, 80, 18)) { Config.animations = !Config.animations; Config.save(); return true; }
        y = t + 30;
        for (Module m : ModuleManager.MODULES) {
            if (m.category != category) continue;
            if (over(mx, my, l + 96, y, 180, 30)) {
                selected = m; binding = false;
                if (mx >= l + 228) { m.setEnabled(!m.enabled); Config.save(); }
                return true;
            }
            y += 34;
        }
        if (selected != null && over(mx, my, l + 284, t + 50, 108, 18)) { binding = true; return true; }
        return false;
    }

    @Override public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
        if (dragging == null) return false;
        dragging.x = Math.clamp((int) e.x() - dragX, 0, width - 20);
        dragging.y = Math.clamp((int) e.y() - dragY, 0, height - 15);
        return true;
    }

    @Override public boolean mouseReleased(MouseButtonEvent e) {
        if (dragging != null) { dragging = null; Config.save(); }
        return true;
    }

    @Override public boolean keyPressed(KeyEvent e) {
        if (binding && selected != null) {
            selected.key = e.key() == InputConstants.KEY_ESCAPE ? -1 : e.key();
            binding = false; Config.save();
            return true;
        }
        return super.keyPressed(e);
    }

    @Override public void onClose() { Config.save(); super.onClose(); }
    @Override public boolean isPauseScreen() { return false; }
}
