package com.example.attributeswap.mixin;

import com.example.attributeswap.AttributeSwapFeature;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftClientMixin {
    @Inject(method = "startAttack", at = @At("HEAD"))
    private void onStartAttack(CallbackInfo ci) {
        AttributeSwapFeature.INSTANCE.onDoAttack();
    }
}
