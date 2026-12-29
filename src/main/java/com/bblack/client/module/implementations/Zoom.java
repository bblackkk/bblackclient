package com.bblack.client.module.implementations;

import com.bblack.client.module.Category;
import com.bblack.client.module.Module;
import net.minecraft.client.Minecraft;

public class Zoom extends Module {
    private int oldFov;
    public Zoom() { super("Zoom", "Yakınlaştırma (tuş ata)", Category.RENDER); }
    @Override public boolean persistent() { return false; }
    @Override protected void onEnable(Minecraft mc) { oldFov = mc.options.fov().get(); mc.options.fov().set(30); }
    @Override protected void onDisable(Minecraft mc) { mc.options.fov().set(oldFov); }
}
