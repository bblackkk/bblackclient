package com.bblack.client.module;

import net.minecraft.client.Minecraft;

public abstract class Module {
    public final String name, description;
    public final Category category;
    public boolean enabled;
    public int key = -1;

    protected Module(String name, String description, Category category) {
        this.name = name; this.description = description; this.category = category;
    }

    public void setEnabled(boolean value) {
        if (enabled == value) return;
        enabled = value;
        try {
            if (value) onEnable(Minecraft.getInstance()); else onDisable(Minecraft.getInstance());
        } catch (Exception e) {
            enabled = false;
            ModuleManager.LOG.error("Module failed: {}", name, e);
        }
    }

    /** false ise modül açık olarak kaydedilmez. */
    public boolean persistent() { return true; }
    protected void onEnable(Minecraft mc) {}
    protected void onDisable(Minecraft mc) {}
    public void tick(Minecraft mc) {}
}
