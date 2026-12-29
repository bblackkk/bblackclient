package com.bblack.client.module.implementations;

import com.bblack.client.module.Category;
import com.bblack.client.module.Module;
import net.minecraft.client.Minecraft;
import java.util.function.Function;

public class HudModule extends Module {
    public int x = 6, y;
    public final Function<Minecraft, String> text;
    public HudModule(String name, String description, int row, Function<Minecraft, String> text) {
        super(name, description, Category.HUD);
        this.y = 6 + row * 18; this.text = text;
    }
}
