package de.cobrax.menu;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class CobraxMenu implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Config.load();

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
            if (p == null) return true;
            if (!overlay) { // Action-Bar nicht zaehlen, sonst doppelt
                Earnings.add(p.player(), p.amount());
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
