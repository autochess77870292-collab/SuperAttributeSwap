package com.example.attributeswap.gui;

import com.example.attributeswap.AttributeSwapConfig;
import com.example.attributeswap.SwapEnums;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

public class AttributeSwapConfigScreen extends Screen {
    private final Screen parent;
    private int y;

    public AttributeSwapConfigScreen(Screen parent) {
        super(Component.translatable("attributeswap.config.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        y = 30;
        int step = 22;

        // --- GENERAL ---
        y = addToggle(cx, step, "attributeswap.config.swap_on_miss",
                AttributeSwapConfig.swapOnMiss, v -> AttributeSwapConfig.swapOnMiss = v);
        y = addToggle(cx, step, "attributeswap.config.swap_back",
                AttributeSwapConfig.swapBack, v -> AttributeSwapConfig.swapBack = v);
        y = addSlider(cx, step, "attributeswap.config.swap_back_delay",
                0, 100, AttributeSwapConfig.swapBackDelay,
                v -> AttributeSwapConfig.swapBackDelay = v);
        y = addCycling(cx, step, "attributeswap.config.mode",
                SwapEnums.Mode.values(), AttributeSwapConfig.mode,
                v -> AttributeSwapConfig.mode = v);
        y = addSlider(cx, step, "attributeswap.config.target_slot",
                1, 9, AttributeSwapConfig.targetSlot,
                v -> AttributeSwapConfig.targetSlot = v);

        // --- SMART SWAPPING ---
        y = addToggle(cx, step, "attributeswap.config.smart_shield_break",
                AttributeSwapConfig.smartShieldBreak, v -> AttributeSwapConfig.smartShieldBreak = v);
        y = addToggle(cx, step, "attributeswap.config.smart_durability",
                AttributeSwapConfig.smartDurability, v -> AttributeSwapConfig.smartDurability = v);
        y = addToggle(cx, step, "attributeswap.config.sword_swapping",
                AttributeSwapConfig.swordSwapping, v -> AttributeSwapConfig.swordSwapping = v);
        y = addToggle(cx, step, "attributeswap.config.mace_swapping",
                AttributeSwapConfig.maceSwapping, v -> AttributeSwapConfig.maceSwapping = v);
        y = addToggle(cx, step, "attributeswap.config.other_swapping",
                AttributeSwapConfig.otherSwapping, v -> AttributeSwapConfig.otherSwapping = v);

        // --- ANTI-CHEAT ---
        y = addCycling(cx, step, "attributeswap.config.anti_cheat_mode",
                SwapEnums.AntiCheatMode.values(), AttributeSwapConfig.antiCheatMode,
                v -> AttributeSwapConfig.antiCheatMode = v);
        y = addToggle(cx, step, "attributeswap.config.no_swap_while_using",
                AttributeSwapConfig.noSwapWhileUsing, v -> AttributeSwapConfig.noSwapWhileUsing = v);

        // --- DONE BUTTON ---
        this.addRenderableWidget(Button.builder(
                Component.translatable("gui.done"),
                b -> {
                    AttributeSwapConfig.save();
                    if (this.minecraft != null) {
                        // В 26.2 screen открывается через minecraft.gui
                        this.minecraft.gui.setScreen(parent);
                    }
                }
        ).bounds(cx - 100, this.height - 28, 200, 20).build());
    }

    private int addToggle(int cx, int step, String key, boolean initial, Consumer<Boolean> setter) {
        Checkbox box = Checkbox.builder(Component.translatable(key), this.font)
                .pos(cx - 155, y)
                .maxWidth(310)
                .selected(initial)
                .onValueChange((checkbox, value) -> setter.accept(value))
                .build();
        this.addRenderableWidget(box);
        return y + step;
    }

    private <T> int addCycling(int cx, int step, String key, T[] values, T current, Consumer<T> setter) {
        // В 26.2 используется CycleButton (Mojang) с билдером
        CycleButton<T> btn = CycleButton.builder(Component.translatable(key))
                .values(values)
                .initially(current)
                .onValueChange((button, value) -> setter.accept(value))
                .bounds(cx - 155, y, 310, 20)
                .build();
        this.addRenderableWidget(btn);
        return y + step;
    }

    private int addSlider(int cx, int step, String key, double min, double max,
                          double current, Consumer<Integer> setter) {
        AbstractSliderButton slider = new AbstractSliderButton(
                cx - 155, y, 310, 20,
                Component.literal(key + ": " + (int) current),
                (current - min) / (max - min)
        ) {
            @Override
            protected void applyValue() {
                double real = min + (max - min) * this.value;
                setter.accept((int) Math.round(real));
            }

            @Override
            protected void updateMessage() {
                double real = min + (max - min) * this.value;
                this.setMessage(Component.literal(key + ": " + (int) Math.round(real)));
            }
        };
        this.addRenderableWidget(slider);
        return y + step;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        // В 26.2 текст рисуется через graphics.text(...)
        graphics.text(this.font, this.title.getString(), this.width / 2 - this.font.width(this.title) / 2, 10, 0xFFFFFF, true);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
