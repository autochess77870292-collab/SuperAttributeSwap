package com.example.attributeswap.util;

import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

public final class EnchantUtil {
    private EnchantUtil() {}

    public static int level(ItemStack stack, Holder<Enchantment> ench) {
        return EnchantmentHelper.getItemEnchantmentLevel(ench, stack);
    }
}
