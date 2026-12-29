package com.bblack.client.module.implementations;

import com.bblack.client.module.Category;
import com.bblack.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DeathScreen;

public class AutoRespawn extends Module {
    public AutoRespawn() { super("Auto Respawn", "Ölünce otomatik doğ", Category.PLAYER); }
    @Override public void tick(Minecraft mc) {
        if (mc.screen instanceof DeathScreen) { mc.player.respawn(); mc.setScreen(null); }
    }
}
