package de.cobrax.menu;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/** Anzeige oben rechts: Zaehler, Spendenziel und Top-Zahler. */
public final class Hud {
    private static final int WIDTH = 130;

    public static void render(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui) return;
        Font font = mc.font;
        // Unter die Effekt-Symbole rutschen, falls welche da sind
        int y = mc.player != null && !mc.player.getActiveEffects().isEmpty() ? 56 : 6;
        int right = g.guiWidth() - 6;

        if (Config.counter) {
            text(g, font, "Verdient: §a" + Earnings.format(Earnings.total()), right, y);
            y += 14;
        }

        if (Config.goalBar) {
            long goal = Config.GOALS[Config.goalIndex];
            double progress = Math.min(1, Earnings.total() / goal);
            text(g, font, "Ziel: " + Earnings.format(Earnings.total()) + " / " + Earnings.format(goal), right, y);
            y += 11;
            g.fill(right - WIDTH, y, right, y + 6, 0x90000000);
            g.fill(right - WIDTH, y, right - WIDTH + (int) (WIDTH * progress), y + 6, progress >= 1 ? 0xFFFFD700 : 0xFF55FF55);
            y += 12;
        }

        if (Config.topPayers && !Earnings.top3().isEmpty()) {
            text(g, font, "§6Top-Zahler", right, y);
            y += 11;
            int place = 1;
            for (var entry : Earnings.top3()) {
                text(g, font, place++ + ". " + entry.getKey() + " §a" + Earnings.format(entry.getValue()), right, y);
                y += 10;
            }
        }
    }

    private static void text(GuiGraphics g, Font font, String line, int right, int y) {
        g.drawString(font, line, right - font.width(line), y, 0xFFFFFFFF, true);
    }
}
