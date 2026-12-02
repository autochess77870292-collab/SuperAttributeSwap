package com.example.attributeswap.mixin;

import com.example.attributeswap.AttributeSwapFeature;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public class MinecraftClientMixin {

    // Метод startAttack возвращает boolean, поэтому используем CallbackInfoReturnable<Boolean>
    @Inject(method = "startAttack", at = @At("HEAD"))
    private void onStartAttack(CallbackInfoReturnable<Boolean> cir) {
        AttributeSwapFeature.INSTANCE.onDoAttack();
    }
}
