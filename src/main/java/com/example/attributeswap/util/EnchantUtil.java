package com.example.attributeswap.util;

import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

public final class EnchantUtil {
    private EnchantUtil() {}

    /** Для случаев, когда у вас уже есть Holder (например, из кода, работающего с реестром). */
    public static int level(ItemStack stack, Holder<Enchantment> ench) {
        return EnchantmentHelper.getItemEnchantmentLevel(ench, stack);
    }

    /** Основной метод для использования с константами из Enchantments (ResourceKey). */
    public static int level(ItemStack stack, ResourceKey<Enchantment> key) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return 0;
        Holder<Enchantment> holder = mc.level.registryAccess()
                .registryOrThrow(Registries.ENCHANTMENT)
                .getHolderOrThrow(key);
        return EnchantmentHelper.getItemEnchantmentLevel(holder, stack);
    }
}
