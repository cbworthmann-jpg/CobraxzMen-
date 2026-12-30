package de.cobrax.menu;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

import java.util.Random;

public final class MoneyAnimation {
    private static final long DURATION = 5000;
    private static long start = -DURATION;
    private static MoneyParser.Payment payment;

    public static void play(MoneyParser.Payment p) {
        payment = p;
        start = System.currentTimeMillis();
        Minecraft.getInstance().getSoundManager()
                .play(SimpleSoundInstance.forUI(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1.0f));
    }

    public static void render(GuiGraphics g) {
        long age = System.currentTimeMillis() - start;
        if (payment == null || age < 0 || age >= DURATION) return;

        int w = g.guiWidth();
        int h = g.guiHeight();
        float t = age / 1000f;
        float fade = Math.min(1f, (DURATION - age) / 800f);
        int alpha = Math.max(8, (int) (255 * fade));

        // Geldregen
        Font font = Minecraft.getInstance().font;
        Random random = new Random(start);
        for (int i = 0; i < 90; i++) {
            float x = random.nextFloat() * w;
            float speed = 60 + random.nextFloat() * 140;
            float y = -random.nextFloat() * h + t * speed * 2;
            if (y < -20 || y > h) continue;
            int color = (alpha << 24) | (i % 3 == 0 ? 0xFFD700 : 0x55FF55);
            drawBig(g, font, "$", x, y, 1.5f + random.nextFloat() * 2f, color);
        }

        // Betrag springt rein
        float pop = Math.min(1f, t / 0.4f);
        float bounce = pop < 1f ? pop * 1.3f : 1f + 0.3f * (float) Math.exp(-(t - 0.4f) * 8);
        float size = Math.max(0.1f, bounce) * Math.min(6f, w / 100f);
        drawBig(g, font, payment.text(), w / 2f, h * 0.30f, size, (alpha << 24) | 0x55FF55);
        drawBig(g, font, "von " + payment.player(), w / 2f, h * 0.30f + size * 8, 2f, (alpha << 24) | 0xFFFFFF);
    }

    private static void drawBig(GuiGraphics g, Font font, String text, float x, float y, float scale, int color) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(scale, scale);
        g.drawString(font, text, -font.width(text) / 2, -font.lineHeight / 2, color, true);
        g.pose().popMatrix();
    }
}
