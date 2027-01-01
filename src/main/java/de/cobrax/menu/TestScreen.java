package de.cobrax.menu;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Ein Test-Knopf fuer jede Animation. */
public class TestScreen extends Screen {
    public TestScreen() {
        super(Component.literal("Animationen testen"));
    }

    @Override
    protected void init() {
        int top = height / 2 - 70;
        for (int i = 0; i < MoneyAnimation.FROM.length; i++) {
            double amount = MoneyAnimation.FROM[i];
            int x = width / 2 + (i % 2 == 0 ? -155 : 5);
            int y = top + (i / 2) * 24;
            addRenderableWidget(Button.builder(Component.literal(MoneyAnimation.RANGE[i]), button -> {
                onClose();
                MoneyAnimation.play(new MoneyParser.Payment("Testspieler", amount, Earnings.format(amount)));
            }).bounds(x, y, 150, 20).build());
        }

        addRenderableWidget(Button.builder(Component.literal("Zurück"),
                        button -> Minecraft.getInstance().setScreen(new MenuScreen()))
                .bounds(width / 2 - 75, top + 126, 150, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(font, title, width / 2, height / 2 - 90, 0xFFFFFFFF);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
