package com.example.attributeswap;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public final class AttributeSwapConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance()
            .getConfigDir().resolve("attributeswap.json");

    // General
    public static SwapEnums.Mode mode = SwapEnums.Mode.Simple;
    public static int targetSlot = 1;
    public static boolean swapOnMiss = false;
    public static boolean swapBack = true;
    public static int swapBackDelay = 2;

    // Smart swapping
    public static boolean smartShieldBreak = true;
    public static boolean smartDurability = true;
    public static boolean swordSwapping = true;
    public static boolean maceSwapping = true;
    public static boolean otherSwapping = true;

    // Sword enchants
    public static boolean enchantFireAspect = true;
    public static boolean enchantLooting = true;
    public static boolean enchantSharpness = true;
    public static boolean enchantSmite = true;
    public static boolean enchantBaneOfArthropods = true;
    public static boolean enchantSweepingEdge = true;

    // Mace enchants
    public static boolean regularMace = true;
    public static boolean enchantDensity = true;
    public static boolean enchantBreach = true;
    public static boolean enchantWindBurst = true;

    // Other enchants
    public static boolean enchantImpaling = true;

    // Weapon filter
    public static boolean onlyOnWeapon = false;
    public static boolean sword = true;
    public static boolean axe = true;
    public static boolean pickaxe = true;
    public static boolean shovel = true;
    public static boolean hoe = true;
    public static boolean mace = true;
    public static boolean trident = true;

    // Anti-cheat
    public static SwapEnums.AntiCheatMode antiCheatMode = SwapEnums.AntiCheatMode.Basic;
    public static boolean noSwapWhileUsing = true;

    private AttributeSwapConfig() {}

    public static void load() {
        try {
            if (!Files.exists(FILE)) { save(); return; }
            Data d = GSON.fromJson(Files.readString(FILE), Data.class);
            if (d == null) return;
            mode = d.mode != null ? d.mode : SwapEnums.Mode.Simple;
            targetSlot = clamp(d.targetSlot, 1, 9);
            swapOnMiss = d.swapOnMiss;
            swapBack = d.swapBack;
            swapBackDelay = clamp(d.swapBackDelay, 0, 100);
            smartShieldBreak = d.smartShieldBreak;
            smartDurability = d.smartDurability;
            swordSwapping = d.swordSwapping;
            maceSwapping = d.maceSwapping;
            otherSwapping = d.otherSwapping;
            enchantFireAspect = d.enchantFireAspect;
            enchantLooting = d.enchantLooting;
            enchantSharpness = d.enchantSharpness;
            enchantSmite = d.enchantSmite;
            enchantBaneOfArthropods = d.enchantBaneOfArthropods;
            enchantSweepingEdge = d.enchantSweepingEdge;
            regularMace = d.regularMace;
            enchantDensity = d.enchantDensity;
            enchantBreach = d.enchantBreach;
            enchantWindBurst = d.enchantWindBurst;
            enchantImpaling = d.enchantImpaling;
            onlyOnWeapon = d.onlyOnWeapon;
            sword = d.sword;
            axe = d.axe;
            pickaxe = d.pickaxe;
            shovel = d.shovel;
            hoe = d.hoe;
            mace = d.mace;
            trident = d.trident;
            antiCheatMode = d.antiCheatMode != null ? d.antiCheatMode : SwapEnums.AntiCheatMode.Basic;
            noSwapWhileUsing = d.noSwapWhileUsing;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void save() {
        try {
            Data d = new Data();
            d.mode = mode;
            d.targetSlot = targetSlot;
            d.swapOnMiss = swapOnMiss;
            d.swapBack = swapBack;
            d.swapBackDelay = swapBackDelay;
            d.smartShieldBreak = smartShieldBreak;
            d.smartDurability = smartDurability;
            d.swordSwapping = swordSwapping;
            d.maceSwapping = maceSwapping;
            d.otherSwapping = otherSwapping;
            d.enchantFireAspect = enchantFireAspect;
            d.enchantLooting = enchantLooting;
            d.enchantSharpness = enchantSharpness;
            d.enchantSmite = enchantSmite;
            d.enchantBaneOfArthropods = enchantBaneOfArthropods;
            d.enchantSweepingEdge = enchantSweepingEdge;
            d.regularMace = regularMace;
            d.enchantDensity = enchantDensity;
            d.enchantBreach = enchantBreach;
            d.enchantWindBurst = enchantWindBurst;
            d.enchantImpaling = enchantImpaling;
            d.onlyOnWeapon = onlyOnWeapon;
            d.sword = sword;
            d.axe = axe;
            d.pickaxe = pickaxe;
            d.shovel = shovel;
            d.hoe = hoe;
            d.mace = mace;
            d.trident = trident;
            d.antiCheatMode = antiCheatMode;
            d.noSwapWhileUsing = noSwapWhileUsing;
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(d));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }

    @SuppressWarnings("unused")
    private static final class Data {
        SwapEnums.Mode mode = SwapEnums.Mode.Simple;
        int targetSlot = 1;
        boolean swapOnMiss = false;
        boolean swapBack = true;
        int swapBackDelay = 2;
        boolean smartShieldBreak = true;
        boolean smartDurability = true;
        boolean swordSwapping = true;
        boolean maceSwapping = true;
        boolean otherSwapping = true;
        boolean enchantFireAspect = true;
        boolean enchantLooting = true;
        boolean enchantSharpness = true;
        boolean enchantSmite = true;
        boolean enchantBaneOfArthropods = true;
        boolean enchantSweepingEdge = true;
        boolean regularMace = true;
        boolean enchantDensity = true;
        boolean enchantBreach = true;
        boolean enchantWindBurst = true;
        boolean enchantImpaling = true;
        boolean onlyOnWeapon = false;
        boolean sword = true;
        boolean axe = true;
        boolean pickaxe = true;
        boolean shovel = true;
        boolean hoe = true;
        boolean mace = true;
        boolean trident = true;
        SwapEnums.AntiCheatMode antiCheatMode = SwapEnums.AntiCheatMode.Basic;
        boolean noSwapWhileUsing = true;
    }
}
