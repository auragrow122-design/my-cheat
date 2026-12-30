package com.nikarho.client;

import com.nikarho.client.config.NikarhoConfig;
import com.nikarho.client.gui.NikarhoGlassScreen;
import com.nikarho.client.modules.EspRenderer;
import com.nikarho.client.modules.OptimizationEngine;
import com.nikarho.client.modules.TriggerBotModule;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class NikarhoClient implements ClientModInitializer {
    public static final String MOD_ID = "nikarho-client";
    public static final String VERSION = "1.21.1 Fabric";

    public static NikarhoConfig CONFIG = new NikarhoConfig();
    private static KeyBinding openGuiKey;

    @Override
    public void onInitializeClient() {
        CONFIG.load();

        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.nikarho.open_gui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.nikarho"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;

            while (openGuiKey.wasPressed()) {
                if (client.currentScreen instanceof NikarhoGlassScreen) {
                    client.setScreen(null);
                } else {
                    client.setScreen(new NikarhoGlassScreen());
                }
            }

            if (CONFIG.triggerBotEnabled) {
                TriggerBotModule.tick(client, CONFIG);
            }

            if (CONFIG.autoSprint && client.options.forwardKey.isPressed() && !client.player.isSneaking()) {
                client.player.setSprinting(true);
            }
        });

        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            if (CONFIG.espEnabled) {
                EspRenderer.render(context, CONFIG);
            }
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            if (!CONFIG.showClientInfo) return;
            drawContext.fill(8, 8, 168, 52, 0xA8140F28);
            drawContext.drawTextWithShadow(
                    net.minecraft.client.MinecraftClient.getInstance().textRenderer,
                    Text.literal("§d§lNIKARHO-Client §71.21.1"),
                    14, 14, 0xFFFFFFFF
            );
            String state = String.format(
                    "TB:%s §7| ESP:%s §7| OPT:%s",
                    CONFIG.triggerBotEnabled ? "§aON" : "§cOFF",
                    CONFIG.espEnabled ? "§aON" : "§cOFF",
                    CONFIG.optimizationEnabled ? "§aON" : "§cOFF"
            );
            drawContext.drawTextWithShadow(
                    net.minecraft.client.MinecraftClient.getInstance().textRenderer,
                    Text.literal(state),
                    14, 28, 0xFFFFFFFF
            );
            drawContext.drawTextWithShadow(
                    net.minecraft.client.MinecraftClient.getInstance().textRenderer,
                    Text.literal("§7FPS: §f" + net.minecraft.client.MinecraftClient.getInstance().getCurrentFps()),
                    14, 40, 0xFFFFFFFF
            );
        });

        if (CONFIG.optimizationEnabled) {
            ClientTickEvents.END_CLIENT_TICK.register(new ClientTickEvents.EndTick() {
                private boolean appliedOnce = false;
                @Override
                public void onEndTick(net.minecraft.client.MinecraftClient client) {
                    if (!appliedOnce && client.options != null) {
                        OptimizationEngine.apply(client, CONFIG);
                        appliedOnce = true;
                    }
                }
            });
        }
    }
}
