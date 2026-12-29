package com.bblack.client;

import com.bblack.client.config.Config;
import com.bblack.client.gui.ClickGUI;
import com.bblack.client.hud.Hud;
import com.bblack.client.module.ModuleManager;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class BBlackClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ModuleManager.init();
        KeyMapping open = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.bblackclient.gui",
                InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyMapping.Category.register(Identifier.fromNamespaceAndPath("bblackclient", "main"))));
        ClientLifecycleEvents.CLIENT_STARTED.register(mc -> Config.load());
        ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> { Config.save(); ModuleManager.shutdown(); });
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (open.consumeClick()) if (mc.screen == null) mc.setScreen(new ClickGUI());
            ModuleManager.tick(mc);
        });
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("bblackclient", "hud"), (g, delta) -> Hud.render(g));
    }
}
