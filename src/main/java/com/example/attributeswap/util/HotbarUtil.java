package com.example.attributeswap.util;

import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.world.item.ItemStack;

import java.util.function.Predicate;

public final class HotbarUtil {
    private static final Minecraft minecraft = Minecraft.getInstance();

    public static int previousSlot = -1;

    private HotbarUtil() {}

    public static boolean swapTo(int slot) {
        if (minecraft.player == null) return false;
        if (slot < 0 || slot > 8) return false;
        if (slot == minecraft.player.getInventory().getSelectedSlot()) return false;

        previousSlot = minecraft.player.getInventory().getSelectedSlot();
        minecraft.player.getInventory().setSelectedSlot(slot);

        if (minecraft.getConnection() != null) {
            minecraft.getConnection().send(new ServerboundSetCarriedItemPacket(slot));
        }
        return true;
    }

    public static void swapBack() {
        if (previousSlot >= 0 && previousSlot <= 8) {
            int target = previousSlot;
            previousSlot = -1;
            swapToRaw(target);
        }
    }

    private static void swapToRaw(int slot) {
        if (minecraft.player == null) return;
        minecraft.player.getInventory().setSelectedSlot(slot);
        if (minecraft.getConnection() != null) {
            minecraft.getConnection().send(new ServerboundSetCarriedItemPacket(slot));
        }
    }

    public static int findInHotbar(Predicate<ItemStack> predicate) {
        if (minecraft.player == null) return -1;
        for (int i = 0; i < 9; i++) {
            if (predicate.test(minecraft.player.getInventory().getItem(i))) return i;
        }
        return -1;
    }

    public static boolean testInMainHand(Predicate<ItemStack> predicate) {
        return minecraft.player != null && predicate.test(minecraft.player.getMainHandItem());
    }
}
