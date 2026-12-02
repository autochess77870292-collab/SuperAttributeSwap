package com.example.attributeswap;

import com.example.attributeswap.gui.AttributeSwapConfigScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public class AttributeSwapClient implements ClientModInitializer {
    private KeyMapping toggleKey;
    private KeyMapping configKey;

    @Override
    public void onInitializeClient() {
        AttributeSwapConfig.load();

        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.attributeswap.toggle",
                GLFW.GLFW_KEY_H,
                "key.category.attributeswap.main"
        ));

        configKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.attributeswap.config",
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "key.category.attributeswap.main"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (toggleKey.consumeClick()) {
                AttributeSwapFeature.INSTANCE.toggle();
            }
            if (configKey.consumeClick()) {
                client.setScreen(new AttributeSwapConfigScreen(null));
            }
            AttributeSwapFeature.INSTANCE.onTick();
        });
    }
}
