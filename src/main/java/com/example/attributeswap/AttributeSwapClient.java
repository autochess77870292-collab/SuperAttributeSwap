package com.example.attributeswap;

import com.example.attributeswap.gui.AttributeSwapConfigScreen;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public class AttributeSwapClient implements ClientModInitializer {
    private KeyMapping toggleKey;
    private KeyMapping configKey;

    @Override
    public void onInitializeClient() {
        AttributeSwapConfig.load();

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("attributeswap", "main")
        );

        toggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.attributeswap.toggle",
                InputConstants.Type.KEYSYM,
                InputConstants.KEY_H,
                category
        ));

        configKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.attributeswap.config",
                InputConstants.Type.KEYSYM,
                InputConstants.KEY_RSHIFT, // В 26.2 используется KEY_RSHIFT
                category
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (toggleKey.consumeClick()) {
                AttributeSwapFeature.INSTANCE.toggle();
            }
            if (configKey.consumeClick()) {
                // В 26.2 screen открывается через client.gui
                client.gui.setScreen(new AttributeSwapConfigScreen(null));
            }
            AttributeSwapFeature.INSTANCE.onTick();
        });
    }
}
