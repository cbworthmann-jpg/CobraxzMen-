package de.cobrax.menu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public class MenuScreen extends Screen {
    public MenuScreen() {
        super(Component.literal("Cobrax Menü"));
    }

    @Override
    protected void init() {
        int left = width / 2 - 155;
        int right = width / 2 + 5;
        int top = height / 2 - 55;

        toggle(left, top, "Geld-Animation", () -> Config.moneyAnimation, () -> Config.moneyAnimation = !Config.moneyAnimation);
        toggle(left, top + 24, "Verdienst-Zähler", () -> Config.counter, () -> Config.counter = !Config.counter);
        toggle(left, top + 48, "Spendenziel", () -> Config.goalBar, () -> Config.goalBar = !Config.goalBar);
        toggle(left, top + 72, "Top-Zahler", () -> Config.topPayers, () -> Config.topPayers = !Config.topPayers);
        toggle(left, top + 96, "Kleines ausblenden", () -> Config.hideSmall, () -> Config.hideSmall = !Config.hideSmall);

        action(right, top, () -> "Animation testen", button -> {
            onClose();
            MoneyAnimation.play(new MoneyParser.Payment("Testspieler", 2_500_000, "$2.5M"));
        });
        action(right, top + 24, () -> "Zähler zurücksetzen", button -> Earnings.reset());
        action(right, top + 48, () -> "Ziel: " + Earnings.format(Config.GOALS[Config.goalIndex]), button -> {
            Config.goalIndex = (Config.goalIndex + 1) % Config.GOALS.length;
            Config.save();
        });
        action(right, top + 96, () -> "Ausblenden unter " + Earnings.format(Config.LIMITS[Config.limitIndex]), button -> {
            Config.limitIndex = (Config.limitIndex + 1) % Config.LIMITS.length;
            Config.save();
        });

        action(width / 2 - 75, top + 128, () -> "Fertig", button -> onClose());
    }

    private void toggle(int x, int y, String name, BooleanSupplier value, Runnable flip) {
        action(x, y, () -> name + ": " + (value.getAsBoolean() ? "§aAN" : "§cAUS"), button -> {
            flip.run();
            Config.save();
        });
    }

    private void action(int x, int y, Supplier<String> label, Button.OnPress press) {
        addRenderableWidget(Button.builder(Component.literal(label.get()), button -> {
            press.onPress(button);
            button.setMessage(Component.literal(label.get()));
        }).bounds(x, y, 150, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(font, title, width / 2, height / 2 - 75, 0xFFFFFFFF);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
