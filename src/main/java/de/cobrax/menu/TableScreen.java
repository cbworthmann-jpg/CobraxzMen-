package de.cobrax.menu;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Zeigt entweder den Verlauf oder die Rekord-Tabelle. */
public class TableScreen extends Screen {
    private static final int ROWS = 10;
    private final boolean records;

    public TableScreen(boolean records) {
        super(Component.literal(records ? "All-Time Records" : "Money History"));
        this.records = records;
    }

    @Override
    protected void init() {
        addRenderableWidget(Button.builder(Component.literal("Back"),
                        button -> Minecraft.getInstance().setScreen(new MenuScreen()))
                .bounds(width / 2 - 75, height / 2 + 90, 150, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        int left = width / 2 - 140;
        int top = height / 2 - 70;
        g.drawCenteredString(font, title, width / 2, height / 2 - 105, 0xFFFFFFFF);

        History.Entry best = History.record();
        if (records && best != null) {
            g.drawCenteredString(font, Component.literal("§6Biggest payment: §a" + Earnings.format(best.amount())
                    + " §ffrom " + best.player()), width / 2, height / 2 - 90, 0xFFFFFFFF);
        }

        row(g, left, top, "§e#", records ? "§ePlayer" : "§eTime", records ? "§eTotal" : "§ePlayer",
                records ? "§eBiggest" : "§eAmount");
        g.fill(left, top + 11, left + 280, top + 12, 0xFFAAAAAA);

        int y = top + 16;
        int place = 1;
        if (records) {
            for (History.Total t : History.totals(ROWS)) {
                row(g, left, y, "" + place++, t.player(), "§a" + Earnings.format(t.sum()),
                        Earnings.format(t.biggest()));
                y += 12;
            }
        } else {
            SimpleDateFormat time = new SimpleDateFormat("MMM d, HH:mm", Locale.ENGLISH);
            for (History.Entry e : History.latest(ROWS)) {
                row(g, left, y, "" + place++, time.format(new Date(e.time())), e.player(),
                        "§a" + Earnings.format(e.amount()));
                y += 12;
            }
        }
        if (place == 1) {
            g.drawCenteredString(font, Component.literal("No payments yet"), width / 2, y + 10, 0xFFAAAAAA);
        }
    }

    private void row(GuiGraphics g, int left, int y, String a, String b, String c, String d) {
        g.drawString(font, a, left, y, 0xFFFFFFFF, true);
        g.drawString(font, b, left + 20, y, 0xFFFFFFFF, true);
        g.drawString(font, c, left + 130, y, 0xFFFFFFFF, true);
        g.drawString(font, d, left + 230, y, 0xFFFFFFFF, true);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
