package com.bblack.client.module.implementations;

import com.bblack.client.module.Category;
import com.bblack.client.module.Module;
import net.minecraft.client.Minecraft;

public class ToggleSprint extends Module {
    public ToggleSprint() { super("Toggle Sprint", "Sürekli koşma", Category.MOVEMENT); }
    @Override public void tick(Minecraft mc) {
        if (mc.screen == null && !mc.options.keySprint.isDown()) mc.options.keySprint.setDown(true);
    }
    @Override protected void onDisable(Minecraft mc) { mc.options.keySprint.setDown(false); }
}
