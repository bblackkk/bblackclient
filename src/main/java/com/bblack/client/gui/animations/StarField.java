package com.bblack.client.gui.animations;

import net.minecraft.client.gui.GuiGraphics;
import java.util.Random;

public class StarField {
    private final Random random = new Random();
    private final float[][] stars = new float[140][3];
    private long shootStart;
    private float shootX, shootY;

    public StarField() {
        for (float[] s : stars) { s[0] = random.nextFloat(); s[1] = random.nextFloat(); s[2] = random.nextFloat(); }
    }

    public void render(GuiGraphics g, int w, int h, int mx, int my, boolean animate) {
        long now = System.currentTimeMillis();
        double t = animate ? (now % 1_000_000) / 1000.0 : 0;
        g.fillGradient(0, 0, w, h, 0xE0050510, 0xE0180C35);
        for (float[] s : stars) {
            float depth = s[2];
            double x = s[0] * w + t * depth * 2;
            if (animate) x -= (mx - w / 2.0) * depth * 0.02;
            double y = s[1] * h - (animate ? (my - h / 2.0) * depth * 0.02 : 0);
            int a = (int) (130 + 110 * Math.sin(t * (0.5 + depth) + depth * 40));
            int px = Math.floorMod((int) x, w), py = Math.floorMod((int) y, h);
            int size = depth > 0.92f ? 2 : 1;
            g.fill(px, py, px + size, py + size, a << 24 | (depth > 0.5f ? 0xCFE8FF : 0xB99CFF));
        }
        if (!animate) return;
        if (now - shootStart > 6000 && random.nextInt(200) == 0) {
            shootStart = now; shootX = random.nextFloat() * w * 0.7f; shootY = random.nextFloat() * h * 0.4f;
        }
        float p = (now - shootStart) / 800f;
        if (p < 1) for (int i = 0; i < 24; i++) {
            int x = (int) (shootX + p * 220 - i * 2), y = (int) (shootY + p * 110 - i);
            g.fill(x, y, x + 2, y + 1, (int) ((1 - p) * (255 - i * 10)) << 24 | 0xE8F4FF);
        }
    }
}
