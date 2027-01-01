package de.cobrax.menu;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

import java.util.Random;

/** Fluessiges Gold: neun Stufen von 1M bis 1B+, je hoeher desto mehr. */
public final class MoneyAnimation {
    public static final double[] FROM = {1e6, 2.5e6, 5e6, 1e7, 2.5e7, 5e7, 1e8, 5e8, 1e9};
    public static final String[] RANGE = {"1M - 2.5M", "2.5M - 5M", "5M - 10M", "10M - 25M", "25M - 50M",
            "50M - 100M", "100M - 500M", "500M - 1B", "1B+"};
    private static final long[] DURATION = {3500, 4000, 4500, 5000, 5500, 6000, 7000, 8000, 10000};
    private static final String[] TITLE = {"Money received!", "NICE!", "HUGE PAYMENT!", "MEGA!!", "JACKPOT!!!",
            "INSANE!", "100M CLUB!", "HALF A BILLION!", "BILLIONAIRE!!!"};
    // Glatte Schrift statt Pixelschrift
    private static final FontDescription BIG =
            new FontDescription.Resource(Identifier.fromNamespaceAndPath("cobraxmenu", "big"));
    private static final FontDescription SMALL =
            new FontDescription.Resource(Identifier.fromNamespaceAndPath("cobraxmenu", "small"));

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

    // Gezeichnet wird auf einer Flaeche mit 1080 Punkten Hoehe, dadurch sind die Formen fein und rund
    public static void render(GuiGraphics g) {
        if (payment == null) return;
        long age = System.currentTimeMillis() - start;
        if (age >= DURATION[tier]) return;

        float k = g.guiHeight() / 1080f;
        int w = (int) (g.guiWidth() / k);
        int h = 1080;
        float t = age / 1000f;
        float fade = Math.max(0f, Math.min(1f, (DURATION[tier] - age) / 900f));
        Random random = new Random(start);

        g.pose().pushMatrix();
        g.pose().scale(k, k);

        // Goldener Schimmer oben und unten
        int glow = (int) ((35 + tier * 10) * fade * Math.min(1f, t * 3));
        g.fillGradient(0, 0, w, h / 2, argb(glow, 0xFFB300), argb(0, 0xFFB300));
        g.fillGradient(0, h / 2, w, h, argb(0, 0xFFB300), argb(glow, 0xFFB300));

        if (tier >= 3) rings(g, w / 2f, h * 0.36f, t, fade);
        coins(g, random, w, h, t, fade, tier == 0 ? 8 : 10 + tier * 3);
        liquid(g, random, w, t, fade);
        sparkles(g, random, w, h, t, fade, 12 + tier * 6);
        if (tier >= 4) sweep(g, w, h, t, fade);
        text(g, w, h, t, fade);

        g.pose().popMatrix();
    }

    /** Gold, das von oben ueber den Rand laeuft und tropft. */
    private static void liquid(GuiGraphics g, Random random, int w, float t, float fade) {
        int drips = 7 + tier * 2;
        float[] center = new float[drips];
        float[] radius = new float[drips];
        float[] length = new float[drips];
        for (int i = 0; i < drips; i++) {
            center[i] = (i + 0.2f + random.nextFloat() * 0.6f) * w / drips;
            radius[i] = 13 + random.nextFloat() * 20;
            float full = 70 + random.nextFloat() * (140 + tier * 28);
            float delay = random.nextFloat() * 0.8f;
            float grow = Math.max(0f, Math.min(1f, (t - delay) / (1.6f + random.nextFloat())));
            length[i] = full * (1 - (1 - grow) * (1 - grow) * (1 - grow));
        }

        float flow = Math.min(1f, t * 2.5f) * fade;
        int alpha = (int) (245 * Math.min(1f, fade * 2));
        for (int x = 0; x < w; x += 4) {
            float edge = 38 + tier * 4 + (float) (Math.sin(x * 0.011 + t * 1.7) * 9 + Math.sin(x * 0.029 - t) * 5);
            float extra = 0;
            for (int i = 0; i < drips; i++) {
                float dx = Math.abs(x + 2 - center[i]);
                float r = radius[i];
                if (dx >= r * 3) continue;
                float neck = 1 - dx / (r * 3);
                float value = neck * neck * neck * 40;
                if (dx < r) {
                    value = Math.max(value, length[i] - r + (float) Math.sqrt(r * r - dx * dx));
                }
                extra = Math.max(extra, value);
            }
            int bottom = (int) ((edge + extra) * flow);
            if (bottom < 12) continue;
            g.fillGradient(x, 0, x + 4, bottom / 2, argb(alpha, 0xB97A00), argb(alpha, 0xFFC21A));
            g.fillGradient(x, bottom / 2, x + 4, bottom, argb(alpha, 0xFFC21A), argb(alpha, 0xE59A00));
            g.fill(x, bottom - 11, x + 4, bottom - 6, argb(alpha, 0xFFE884));
            g.fill(x, bottom - 3, x + 4, bottom, argb(alpha, 0xA86B00));
            g.fill(x, 9, x + 4, 14, argb(alpha / 2, 0xFFF6C4));
        }

        // Einzelne Tropfen, die sich loesen und fallen
        for (int i = 0; i < drips; i += 2) {
            float since = t - 1.4f - i * 0.17f;
            if (since < 0) continue;
            float phase = since % 1.8f;
            float y = (38 + length[i]) * flow + 520 * phase * phase;
            float r = radius[i] * 0.55f;
            disc(g, center[i], y, r, r, argb(alpha, 0xFFC21A));
            for (int n = 0; n < r * 2; n += 3) {
                float half = r * 0.85f * (1 - n / (r * 2));
                g.fill((int) (center[i] - half), (int) (y - r * 0.5f - n - 3), (int) (center[i] + half),
                        (int) (y - r * 0.5f - n), argb(alpha, 0xFFC21A));
            }
            disc(g, center[i] - r * 0.35f, y - r * 0.2f, r * 0.22f, r * 0.3f, argb(alpha, 0xFFF6C4));
        }
    }

    /** Runde Muenzen, die sich beim Fallen drehen. */
    private static void coins(GuiGraphics g, Random random, int w, int h, float t, float fade, int count) {
        int alpha = (int) (235 * fade);
        for (int i = 0; i < count; i++) {
            float x = random.nextFloat() * w;
            float r = 14 + random.nextFloat() * 20;
            float speed = 260 + random.nextFloat() * 340;
            float y = -random.nextFloat() * h * 0.9f - r + t * speed;
            float turn = (float) Math.abs(Math.cos(t * (3 + random.nextFloat() * 3) + i));
            if (y < -r || y > h + r) continue;
            float rx = Math.max(3f, r * turn);
            disc(g, x, y, rx, r, argb(alpha, 0xB97A00));
            disc(g, x, y, rx * 0.8f, r * 0.8f, argb(alpha, 0xFFCF33));
            disc(g, x - rx * 0.25f, y - r * 0.3f, rx * 0.25f, r * 0.25f, argb(alpha, 0xFFF3B0));
        }
    }

    private static void disc(GuiGraphics g, float cx, float cy, float rx, float ry, int color) {
        for (float dy = -ry; dy < ry; dy += 3) {
            float mid = (dy + 1.5f) / ry;
            float half = rx * (float) Math.sqrt(Math.max(0f, 1 - mid * mid));
            g.fill((int) (cx - half), (int) (cy + dy), (int) (cx + half), (int) (cy + Math.min(ry, dy + 3)), color);
        }
    }

    /** Vierzackige Sterne, die aufblitzen. */
    private static void sparkles(GuiGraphics g, Random random, int w, int h, float t, float fade, int count) {
        for (int i = 0; i < count; i++) {
            int x = (int) (random.nextFloat() * w);
            int y = (int) (random.nextFloat() * h);
            float size = 10 + random.nextFloat() * 18;
            float pulse = (float) Math.sin(t * 4 + random.nextFloat() * 6.3f);
            if (pulse <= 0) continue;
            int r = (int) (size * pulse);
            int color = argb((int) (255 * pulse * fade), 0xFFF3B0);
            for (int d = -r; d < r; d += 2) {
                float q = 1 - Math.abs(d + 1) / (float) (r + 1);
                int half = Math.max(1, (int) (r * q * q * q));
                g.fill(x - half, y + d, x + half, y + d + 2, color);
                g.fill(x + d, y - half, x + d + 2, y + half, color);
            }
        }
    }

    /** Goldene Schockwellen. */
    private static void rings(GuiGraphics g, float cx, float cy, float t, float fade) {
        for (int ring = 0; ring < 3; ring++) {
            float age = t - ring * 0.35f;
            if (age <= 0 || age > 1.6f) continue;
            float radius = 900 * (1 - (float) Math.pow(1 - age / 1.6f, 3));
            int color = argb((int) (220 * (1 - age / 1.6f) * fade), 0xFFD54A);
            for (int i = 0; i < 180; i++) {
                double angle = i * Math.PI / 90;
                int x = (int) (cx + Math.cos(angle) * radius);
                int y = (int) (cy + Math.sin(angle) * radius);
                g.fill(x - 5, y - 5, x + 5, y + 5, color);
            }
        }
    }

    /** Lichtstreifen, der schraeg ueber den Bildschirm zieht. */
    private static void sweep(GuiGraphics g, int w, int h, float t, float fade) {
        float progress = (t % 2.2f) / 0.9f;
        if (progress > 1) return;
        float head = -500 + progress * (w + 1000);
        for (int y = 0; y < h; y += 8) {
            int x = (int) (head - y * 0.35f);
            g.fill(x, y, x + 150, y + 8, argb((int) (28 * fade), 0xFFF6C4));
            g.fill(x + 50, y, x + 100, y + 8, argb((int) (34 * fade), 0xFFFFFF));
        }
    }

    private static void text(GuiGraphics g, int w, int h, float t, float fade) {
        // Betrag federt herein und zaehlt dabei hoch
        float p = Math.min(1f, t / 0.5f) - 1;
        float pop = Math.max(0.05f, 1 + 2.7f * p * p * p + 1.7f * p * p);
        float counting = Math.min(1f, t / 0.9f);
        String amount = counting < 1
                ? Earnings.format(payment.amount() * (1 - Math.pow(1 - counting, 3)))
                : payment.text();

        float size = (11f + tier * 0.7f) * pop;
        float x = w / 2f;
        float y = h * 0.36f;
        line(g, BIG, amount, x, y, size, 0xFFD23F, fade);
        line(g, SMALL, TITLE[tier], x, y - size * 9 - 12, 5f + tier * 0.25f, 0xFFFFFF, fade);
        line(g, SMALL, "from " + payment.player(), x, y + size * 8 + 14, 4f, 0xFFF0B8, fade);
    }

    private static void line(GuiGraphics g, FontDescription face, String text, float x, float y, float scale,
                             int rgb, float fade) {
        Font font = Minecraft.getInstance().font;
        Component line = Component.literal(text).withStyle(style -> style.withFont(face));
        int alpha = Math.max(8, (int) (255 * fade));
        int left = -font.width(line) / 2;
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(scale, scale);
        // Dunkler Rand, damit man die Schrift auf Gold lesen kann
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                if (dx == 0 && dy == 0) continue;
                g.pose().pushMatrix();
                g.pose().translate(dx * 0.6f, dy * 0.6f);
                g.drawString(font, line, left, -6, argb(alpha / 3, 0x2A1800), false);
                g.pose().popMatrix();
            }
        }
        g.drawString(font, line, left, -6, argb(alpha, rgb), false);
        g.pose().popMatrix();
    }

    private static int argb(int alpha, int rgb) {
        return (Math.max(0, Math.min(255, alpha)) << 24) | rgb;
    }
}
