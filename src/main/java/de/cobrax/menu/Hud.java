package de.cobrax.menu;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/** Anzeige oben links: Zaehler, Spendenziel und Top-Zahler. */
public final class Hud {
    private static final int X = 6;
    private static final int WIDTH = 130;

    public static void render(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui) return;
        Font font = mc.font;
        int y = 6;

        if (Config.counter) {
            g.drawString(font, "Verdient: §a" + Earnings.format(Earnings.total()), X, y, 0xFFFFFFFF, true);
            y += 14;
        }

        if (Config.goalBar) {
            long goal = Config.GOALS[Config.goalIndex];
            double progress = Math.min(1, Earnings.total() / goal);
            g.drawString(font, "Ziel: " + Earnings.format(Earnings.total()) + " / " + Earnings.format(goal),
                    X, y, 0xFFFFFFFF, true);
            y += 11;
            g.fill(X, y, X + WIDTH, y + 6, 0x90000000);
            g.fill(X, y, X + (int) (WIDTH * progress), y + 6, progress >= 1 ? 0xFFFFD700 : 0xFF55FF55);
            y += 12;
        }

        if (Config.topPayers && !Earnings.top3().isEmpty()) {
            g.drawString(font, "§6Top-Zahler", X, y, 0xFFFFFFFF, true);
            y += 11;
            int place = 1;
            for (var entry : Earnings.top3()) {
                g.drawString(font, place++ + ". " + entry.getKey() + " §a" + Earnings.format(entry.getValue()),
                        X, y, 0xFFFFFFFF, true);
                y += 10;
            }
        }
    }
}
