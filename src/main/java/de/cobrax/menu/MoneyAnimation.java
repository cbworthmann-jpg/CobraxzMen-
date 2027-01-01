package de.cobrax.menu;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

import java.util.Random;

/** Neun Stufen von 1M bis 1B+. */
public final class MoneyAnimation {
    public static final double[] FROM = {1e6, 2.5e6, 5e6, 1e7, 2.5e7, 5e7, 1e8, 5e8, 1e9};
    public static final String[] RANGE = {"1M - 2.5M", "2.5M - 5M", "5M - 10M", "10M - 25M", "25M - 50M",
            "50M - 100M", "100M - 500M", "500M - 1B", "ab 1B"};
    private static final long[] DURATION = {3500, 4000, 4500, 5000, 5500, 6000, 7000, 8000, 10000};
    private static final String[] TITLE = {"Geld erhalten!", "NICE!", "FETTE ZAHLUNG!", "MEGA!!", "JACKPOT!!!",
            "UNGLAUBLICH!", "100M CLUB!", "HALBE MILLIARDE!", "MILLIARDÄR!!!"};
    private static final int[] COLOR = {0x55FF55, 0xFFD700, 0x55FFFF, 0xFF55FF, 0xFFAA00,
            0xFF5555, 0x55FFFF, 0xFFD700, 0xFFD700};
    private static final int[] CONFETTI = {0xFF5555, 0x55FF55, 0x5599FF, 0xFFFF55, 0xFF55FF, 0x55FFFF};

    private static long start;
    private static int tier;
    private static MoneyParser.Payment payment;

    static int tierFor(double amount) {
        for (int i = FROM.length - 1; i > 0; i--) {
            if (amount >= FROM[i]) return i;
        }
        return 0;
    }

    public static void play(MoneyParser.Payment p) {
        payment = p;
        tier = tierFor(p.amount());
        start = System.currentTimeMillis();
        SoundEvent sound = switch (tier) {
            case 0 -> SoundEvents.PLAYER_LEVELUP;
            case 1 -> SoundEvents.UI_TOAST_CHALLENGE_COMPLETE;
            case 2 -> SoundEvents.FIREWORK_ROCKET_TWINKLE;
            case 3 -> SoundEvents.FIREWORK_ROCKET_LARGE_BLAST;
            case 4 -> SoundEvents.TOTEM_USE;
            case 5 -> SoundEvents.BEACON_ACTIVATE;
            case 6 -> SoundEvents.LIGHTNING_BOLT_THUNDER;
            case 7 -> SoundEvents.ENDER_DRAGON_GROWL;
            default -> SoundEvents.ENDER_DRAGON_DEATH;
        };
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(sound, 1.0f));
    }

    public static void render(GuiGraphics g) {
        if (payment == null) return;
        long age = System.currentTimeMillis() - start;
        if (age >= DURATION[tier]) return;

        int w = g.guiWidth();
        int h = g.guiHeight();
        float t = age / 1000f;
        float fade = Math.min(1f, (DURATION[tier] - age) / 800f);
        int alpha = Math.max(8, (int) (255 * fade));
        Font font = Minecraft.getInstance().font;
        Random random = new Random(start);

        // Heller Blitz am Anfang (nur grosse Betraege)
        if (tier >= 3 && age < 500) {
            int flash = (int) (110 * (1 - age / 500f));
            g.fill(0, 0, w, h, (flash << 24) | (COLOR[tier] & 0xFFFFFF));
        }

        // Regen: Dollar oder Diamanten
        switch (tier) {
            case 0 -> rain(g, font, random, "$", w, h, t, alpha, 25, 0x55FF55);
            case 1 -> rain(g, font, random, "$", w, h, t, alpha, 100, 0xFFD700);
            case 4 -> rain(g, font, random, "$", w, h, t, alpha, 160, 0xFFD700);
            case 5 -> rain(g, font, random, "◆", w, h, t, alpha, 120, 0xFF5555);
            case 6 -> rain(g, font, random, "◆", w, h, t, alpha, 140, 0x55FFFF);
            case 7 -> rain(g, font, random, "$", w, h, t, alpha, 220, 0xFFD700);
            case 8 -> {
                rain(g, font, random, "$", w, h, t, alpha, 220, 0xFFD700);
                rain(g, font, random, "◆", w, h, t, alpha, 100, 0x55FFFF);
            }
            default -> { }
        }

        // Konfetti-Explosion aus der Mitte
        if (tier == 2 || tier == 4 || tier == 8) {
            burst(g, random, w / 2f, h * 0.35f, t, alpha, 160, -1);
        }

        // Feuerwerk an zufaelligen Stellen
        if (tier >= 5) {
            int rockets = 3 + (tier - 5) * 3;
            for (int i = 0; i < rockets; i++) {
                float delay = i * (DURATION[tier] / 1000f - 2) / rockets;
                float x = w * (0.1f + random.nextFloat() * 0.8f);
                float y = h * (0.1f + random.nextFloat() * 0.5f);
                int color = CONFETTI[random.nextInt(CONFETTI.length)];
                float since = t - delay;
                if (since >= 0 && since < 1.5f) {
                    burst(g, random, x, y, since, alpha, 60, color);
                } else {
                    for (int skip = 0; skip < 120; skip++) random.nextFloat();
                }
            }
        }

        // Ringe aus Dollarzeichen
        if (tier == 3 || tier == 4 || tier >= 7) {
            for (int ring = 0; ring < 3; ring++) {
                float radius = (t - ring * 0.5f) * 180;
                if (radius <= 0) continue;
                for (int i = 0; i < 20; i++) {
                    double angle = i * Math.PI / 10 + t;
                    drawBig(g, font, "$", w / 2f + (float) Math.cos(angle) * radius,
                            h * 0.35f + (float) Math.sin(angle) * radius, 2f, (alpha << 24) | COLOR[tier]);
                }
            }
        }

        // Leuchtender Rahmen ab 100M
        if (tier >= 6) {
            int rgb = tier >= 7 ? CONFETTI[(int) (age / 250 % CONFETTI.length)] : COLOR[tier];
            int color = ((alpha * 2 / 3) << 24) | rgb;
            int d = 3 + (tier - 6) * 2;
            g.fill(0, 0, w, d, color);
            g.fill(0, h - d, w, h, color);
            g.fill(0, d, d, h - d, color);
            g.fill(w - d, d, w, h - d, color);
        }

        // Titel, Betrag und Name
        float pop = Math.min(1f, t / 0.4f);
        float bounce = pop < 1f ? pop * 1.3f : 1f + 0.3f * (float) Math.exp(-(t - 0.4f) * 8);
        float size = Math.max(0.1f, bounce) * Math.min(3f + tier * 0.5f, w / 90f);
        float shake = tier >= 3 && t < 1.5f ? (float) Math.sin(t * 60) * 4 : 0;
        int color = tier == 4 || tier == 8 ? CONFETTI[(int) (age / 120 % CONFETTI.length)] : COLOR[tier];
        float x = w / 2f + shake;
        float y = h * 0.30f;
        drawBig(g, font, TITLE[tier], x, y - size * 7 - 6, 1.5f + tier * 0.2f, (alpha << 24) | color);
        drawBig(g, font, payment.text(), x, y, size, (alpha << 24) | color);
        drawBig(g, font, "von " + payment.player(), x, y + size * 8, 2f, (alpha << 24) | 0xFFFFFF);
    }

    private static void burst(GuiGraphics g, Random random, float cx, float cy, float t, int alpha,
                              int count, int color) {
        for (int i = 0; i < count; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            float speed = 40 + random.nextFloat() * 180;
            int x = (int) (cx + Math.cos(angle) * speed * t);
            int y = (int) (cy + Math.sin(angle) * speed * t + 60 * t * t);
            int rgb = color >= 0 ? color : CONFETTI[i % CONFETTI.length];
            g.fill(x, y, x + 3, y + 3, (alpha << 24) | rgb);
        }
    }

    private static void rain(GuiGraphics g, Font font, Random random, String symbol, int w, int h, float t, int alpha,
                             int count, int color) {
        for (int i = 0; i < count; i++) {
            float x = random.nextFloat() * w;
            float speed = 120 + random.nextFloat() * 280;
            float y = -random.nextFloat() * h + t * speed;
            float scale = 1.5f + random.nextFloat() * 2f;
            if (y < -20 || y > h) continue;
            drawBig(g, font, symbol, x, y, scale, (alpha << 24) | color);
        }
    }

    private static void drawBig(GuiGraphics g, Font font, String text, float x, float y, float scale, int color) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(scale, scale);
        g.drawString(font, text, -font.width(text) / 2, -font.lineHeight / 2, color, true);
        g.pose().popMatrix();
    }
}
