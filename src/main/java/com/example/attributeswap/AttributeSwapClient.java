package com.example.attributeswap;

import com.example.attributeswap.gui.AttributeSwapConfigScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import com.mojang.blaze3d.platform.InputConstants;

public class AttributeSwapClient implements ClientModInitializer {
    private KeyMapping toggleKey;
    private KeyMapping configKey;

    @Override
    public void onInitializeClient() {
        AttributeSwapConfig.load();

        // В 26.2 категория создается через register и принимает Identifier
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
                InputConstants.KEY_RIGHT_SHIFT,
                category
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
