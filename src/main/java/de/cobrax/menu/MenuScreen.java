package de.cobrax.menu;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public class MenuScreen extends Screen {
    public MenuScreen() {
        super(Component.literal("Cobrax Menu"));
    }

    @Override
    protected void init() {
        int left = width / 2 - 155;
        int right = width / 2 + 5;
        int top = height / 2 - 80;

        toggle(left, top, "Money Animation", () -> Config.moneyAnimation, () -> Config.moneyAnimation = !Config.moneyAnimation);
        toggle(left, top + 24, "Earnings Counter", () -> Config.counter, () -> Config.counter = !Config.counter);
        toggle(left, top + 48, "Donation Goal", () -> Config.goalBar, () -> Config.goalBar = !Config.goalBar);
        toggle(left, top + 72, "Top Donors", () -> Config.topPayers, () -> Config.topPayers = !Config.topPayers);
        toggle(left, top + 96, "Hide Small", () -> Config.hideSmall, () -> Config.hideSmall = !Config.hideSmall);

        action(right, top, () -> "Test Animations...",
                button -> Minecraft.getInstance().setScreen(new TestScreen()));
        action(right, top + 24, () -> "Reset Counter", button -> Earnings.reset());
        action(right, top + 48, () -> "Goal: " + Earnings.format(Config.GOALS[Config.goalIndex]), button -> {
            Config.goalIndex = (Config.goalIndex + 1) % Config.GOALS.length;
            Config.save();
        });
        action(right, top + 96, () -> "Hide below " + Earnings.format(Config.LIMITS[Config.limitIndex]), button -> {
            Config.limitIndex = (Config.limitIndex + 1) % Config.LIMITS.length;
            Config.save();
        });

        toggle(left, top + 120, "Save History", () -> Config.history, () -> Config.history = !Config.history);
        action(right, top + 72, () -> "Money History...",
                button -> Minecraft.getInstance().setScreen(new TableScreen(false)));
        action(right, top + 120, () -> "All-Time Records...",
                button -> Minecraft.getInstance().setScreen(new TableScreen(true)));

        action(width / 2 - 75, top + 152, () -> "Done", button -> onClose());
    }

    private void toggle(int x, int y, String name, BooleanSupplier value, Runnable flip) {
        action(x, y, () -> name + ": " + (value.getAsBoolean() ? "§aON" : "§cOFF"), button -> {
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
        graphics.drawCenteredString(font, title, width / 2, height / 2 - 97, 0xFFFFFFFF);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
