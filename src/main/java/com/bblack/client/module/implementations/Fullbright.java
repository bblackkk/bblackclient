package com.bblack.client.module.implementations;

import com.bblack.client.module.Category;
import com.bblack.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public class Fullbright extends Module {
    public Fullbright() { super("Fullbright", "Karanlıkta net görüş", Category.RENDER); }
    @Override public void tick(Minecraft mc) {
        if (!mc.player.hasEffect(MobEffects.NIGHT_VISION))
            mc.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, MobEffectInstance.INFINITE_DURATION, 0, false, false, false));
    }
    @Override protected void onDisable(Minecraft mc) {
        if (mc.player == null) return;
        var e = mc.player.getEffect(MobEffects.NIGHT_VISION);
        if (e != null && e.isInfiniteDuration() && !e.isVisible()) mc.player.removeEffect(MobEffects.NIGHT_VISION);
    }
}
