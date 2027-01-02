package de.cobrax.menu;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.Locale;

public class CobraxMenu implements ClientModInitializer {
    private MoneyParser.Payment last;
    private boolean lastOverlay;
    private long lastTime;

    // Dieselbe Zahlung kann im Chat UND ueber der Hotbar stehen: nur einmal zaehlen
    private boolean isDuplicate(MoneyParser.Payment p, boolean overlay) {
        long now = System.currentTimeMillis();
        if (p.equals(last) && overlay != lastOverlay && now - lastTime < 1500) {
            last = null;
            return true;
        }
        last = p;
        lastOverlay = overlay;
        lastTime = now;
        return false;
    }

    // Zur Fehlersuche: nicht erkannte Zahlungszeilen in config/cobraxmenu-debug.txt schreiben
    private static void logUnknown(String line) {
        String lower = line.toLowerCase(Locale.ROOT);
        if (!lower.contains("gezahlt") && !lower.contains("paid you")) return;
        try {
            Files.writeString(FabricLoader.getInstance().getConfigDir().resolve("cobraxmenu-debug.txt"),
                    line + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.err.println("Cobrax Menu: " + e.getMessage());
        }
    }

    @Override
    public void onInitializeClient() {
        Config.load();
        History.load();

        KeyMapping open = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.cobraxmenu.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, KeyMapping.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (open.consumeClick()) {
                client.setScreen(new MenuScreen());
            }
        });

        // ALLOW_GAME sieht jede Server-Nachricht, auch die, die danach ausgeblendet wird
        ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) -> {
            MoneyParser.Payment p = MoneyParser.parse(message.getString());
            if (p == null) {
                logUnknown(message.getString());
                return true;
            }
            if (!isDuplicate(p, overlay)) {
                Earnings.add(p.player(), p.amount());
                if (Config.history) {
                    History.add(p.player(), p.amount());
                }
                if (Config.moneyAnimation && p.amount() >= MoneyParser.MINIMUM) {
                    MoneyAnimation.play(p);
                }
            }
            return !(Config.hideSmall && p.amount() < Config.LIMITS[Config.limitIndex]);
        });

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("cobraxmenu", "hud"),
                (graphics, delta) -> {
                    Hud.render(graphics);
                    MoneyAnimation.render(graphics);
                });
    }
}
