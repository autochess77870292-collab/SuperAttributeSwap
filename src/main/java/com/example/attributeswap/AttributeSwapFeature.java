package com.example.attributeswap;

import com.example.attributeswap.util.EnchantUtil;
import com.example.attributeswap.util.HotbarUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.concurrent.ThreadLocalRandom;

public final class AttributeSwapFeature {
    public static final AttributeSwapFeature INSTANCE = new AttributeSwapFeature();

    private final Minecraft minecraft = Minecraft.getInstance();

    public boolean enabled = false;
    private int backTimer;
    private boolean awaitingBack;
    private long nextSwapAllowedMs;

    private AttributeSwapFeature() {}

    public void toggle() {
        enabled = !enabled;
        if (!enabled) resetTimers();
    }

    private void resetTimers() {
        backTimer = 0;
        awaitingBack = false;
        nextSwapAllowedMs = 0;
    }

    // ---------- События (вызываются из миксинов) ----------

    /**
     * Вызывается из MinecraftClientMixin при атаке (startAttack).
     */
    public void onDoAttack() {
        if (!enabled) return;
        if (minecraft.hitResult == null || minecraft.hitResult.getType() == HitResult.Type.BLOCK) return;
        if (!canSwapByWeapon()) return;

        if (minecraft.hitResult instanceof EntityHitResult ehr) {
            if (AttributeSwapConfig.mode == SwapEnums.Mode.Simple) {
                if (!AttributeSwapConfig.swapOnMiss) {
                    performSwap(ehr.getEntity());
                    return;
                }
            } else if (isWithinMeleeRange(ehr)) {
                performSwap(ehr.getEntity());
                return;
            }
        }

        if (AttributeSwapConfig.mode == SwapEnums.Mode.Smart || !AttributeSwapConfig.swapOnMiss) return;
        doSwap(AttributeSwapConfig.targetSlot - 1);
    }

    /**
     * Вызывается из ClientPlayerInteractionManagerMixin при атаке по сущности.
     */
    public void onAttackEntity(Entity target) {
        if (!enabled) return;
        if (!canSwapByWeapon()) return;
        if (AttributeSwapConfig.mode == SwapEnums.Mode.Simple && AttributeSwapConfig.swapOnMiss) return;
        performSwap(target);
    }

    /**
     * Вызывается каждый клиентский тик из AttributeSwapClient.
     */
    public void onTick() {
        if (!enabled || !awaitingBack) return;
        if (backTimer-- > 0) return;
        HotbarUtil.swapBack();
        awaitingBack = false;
    }

    // ---------- Ядро логики ----------

    private void performSwap(Entity target) {
        if (awaitingBack) return;
        if (AttributeSwapConfig.mode == SwapEnums.Mode.Simple) {
            doSwap(AttributeSwapConfig.targetSlot - 1);
        } else {
            int slot = getSmartSlot(target);
            if (slot != -1) doSwap(slot);
        }
    }

    private void doSwap(int slotIndex) {
        if (awaitingBack) return;
        if (minecraft.player == null) return;
        if (slotIndex < 0 || slotIndex > 8) return;
        if (slotIndex == minecraft.player.getInventory().selected) return;
        if (!antiCheatAllowsSwap()) return;
        if (!HotbarUtil.swapTo(slotIndex)) return;

        recordSwap();
        awaitingBack = AttributeSwapConfig.swapBack;
        if (awaitingBack) backTimer = AttributeSwapConfig.swapBackDelay;
    }

    private boolean antiCheatAllowsSwap() {
        if (AttributeSwapConfig.antiCheatMode == SwapEnums.AntiCheatMode.Off) return true;
        if (minecraft.player == null || minecraft.level == null) return false;

        if (AttributeSwapConfig.noSwapWhileUsing && minecraft.player.isUsingItem()) return false;
        if (System.currentTimeMillis() < nextSwapAllowedMs) return false;

        // 4% шанс полностью пропустить свап (имитация человеческого фактора)
        return ThreadLocalRandom.current().nextInt(100) >= 4;
    }

    private int getRandomSwapDelayTicks() {
        int r = ThreadLocalRandom.current().nextInt(100);
        if (r < 54) return 0;
        if (r < 84) return 1;
        if (r < 94) return 2;
        if (r < 97) return 3;
        return 4;
    }

    private void recordSwap() {
        nextSwapAllowedMs = System.currentTimeMillis() + getRandomSwapDelayTicks() * 50L;
    }

    private boolean canSwapByWeapon() {
        if (!AttributeSwapConfig.onlyOnWeapon) return true;
        return HotbarUtil.testInMainHand(item ->
                (AttributeSwapConfig.sword && item.is(ItemTags.SWORDS)) ||
                (AttributeSwapConfig.axe && item.is(ItemTags.AXES)) ||
                (AttributeSwapConfig.pickaxe && item.is(ItemTags.PICKAXES)) ||
                (AttributeSwapConfig.shovel && item.is(ItemTags.SHOVELS)) ||
                (AttributeSwapConfig.hoe && item.is(ItemTags.HOES)) ||
                (AttributeSwapConfig.mace && item.getItem() instanceof MaceItem) ||
                (AttributeSwapConfig.trident && item.getItem() instanceof TridentItem)
        );
    }

    private int getSmartSlot(Entity target) {
        if (minecraft.player == null) return -1;
        ItemStack current = minecraft.player.getMainHandItem();

        // 1. Ломаем щит топором, если цель блокирует
        if (target instanceof LivingEntity living && living.isBlocking()
                && AttributeSwapConfig.smartShieldBreak) {
            if (current.is(ItemTags.AXES)) return -1;
            int axeSlot = HotbarUtil.findInHotbar(s -> s.is(ItemTags.AXES));
            if (axeSlot != -1) return axeSlot;
        }

        boolean falling = minecraft.player.fallDistance > 1.5f && !minecraft.player.isFallFlying();
        boolean durability = AttributeSwapConfig.smartDurability;

        boolean isLiving = target instanceof LivingEntity;
        boolean isPlayer = target instanceof Player;
        boolean onFire = target != null && target.isOnFire();
        boolean undead = target != null && target.getType().is(EntityTypeTags.SENSITIVE_TO_SMITE);
        boolean arthropod = target != null && target.getType().is(EntityTypeTags.SENSITIVE_TO_BANE_OF_ARTHROPODS);
        boolean aquatic = target != null && target.getType().is(EntityTypeTags.SENSITIVE_TO_IMPALING);
        boolean fireResist = isLiving && (((LivingEntity) target).hasEffect(MobEffects.FIRE_RESISTANCE)
                || hasFireProtectionArmor((LivingEntity) target));
        double armor = isLiving ? ((LivingEntity) target).getAttributeValue(Attributes.ARMOR) : 0;
        float health = isLiving ? ((LivingEntity) target).getHealth() : 0;

        int bestSlot = -1;
        double bestScore = scoreItem(current, falling, durability, isLiving, isPlayer,
                onFire, fireResist, undead, arthropod, aquatic, armor, health);

        for (int i = 0; i < 9; i++) {
            if (i == minecraft.player.getInventory().selected) continue;
            ItemStack stack = minecraft.player.getInventory().getItem(i);
            if (stack.isEmpty() && !durability) continue;

            double score = scoreItem(stack, falling, durability, isLiving, isPlayer,
                    onFire, fireResist, undead, arthropod, aquatic, armor, health);
            if (score > bestScore) {
                bestScore = score;
                bestSlot = i;
            }
        }
        return bestSlot;
    }

    private boolean isWithinMeleeRange(EntityHitResult hitResult) {
        double range = minecraft.player.getEntityInteractionRange();
        return hitResult.getLocation().distanceToSqr(minecraft.player.getEyePosition()) <= range * range;
    }

    // ---------- Оценка предметов ----------

    private double scoreItem(ItemStack stack, boolean falling, boolean durability,
                             boolean isLiving, boolean isPlayer, boolean onFire, boolean fireResist,
                             boolean undead, boolean arthropod, boolean aquatic,
                             double armor, float health) {
        double score = 0;
        if (durability) score += durabilityScore(stack);
        if (stack.isEmpty()) return score;
        score += combatScore(stack, falling, isLiving, isPlayer, onFire, fireResist,
                undead, arthropod, aquatic, armor, health);
        return score;
    }

    private double durabilityScore(ItemStack stack) {
        if (!stack.isDamageableItem()) return 4;
        int unbreaking = EnchantUtil.level(stack, Enchantments.UNBREAKING);
        return unbreaking > 0 ? unbreaking * 0.05 : 0;
    }

    private double combatScore(ItemStack stack, boolean falling, boolean isLiving, boolean isPlayer,
                               boolean onFire, boolean fireResist, boolean undead, boolean arthropod,
                               boolean aquatic, double armor, float health) {
        double score = 0;
        if (AttributeSwapConfig.swordSwapping) {
            score += fireAspectScore(stack, onFire, fireResist);
            score += lootingScore(stack, isPlayer, isLiving, onFire, health);
            score += sharpnessScore(stack, onFire);
            score += smiteScore(stack, undead, onFire);
            score += baneScore(stack, arthropod, onFire);
            score += sweepingScore(stack);
        }
        if (AttributeSwapConfig.maceSwapping) {
            score += breachScore(stack, isLiving, armor);
            score += densityScore(stack, falling);
            score += windBurstScore(stack, falling);
            score += maceScore(stack, falling);
        }
        if (AttributeSwapConfig.otherSwapping) {
            score += impalingScore(stack, aquatic);
        }
        return score;
    }

    private double fireAspectScore(ItemStack stack, boolean onFire, boolean fireResist) {
        if (!AttributeSwapConfig.enchantFireAspect || onFire || fireResist) return 0;
        return EnchantUtil.level(stack, Enchantments.FIRE_ASPECT) > 0 ? 30 : 0;
    }

    private double lootingScore(ItemStack stack, boolean isPlayer, boolean isLiving, boolean onFire, float health) {
        if (!AttributeSwapConfig.enchantLooting || isPlayer) return 0;
        int lvl = EnchantUtil.level(stack, Enchantments.LOOTING);
        if (lvl <= 0) return 0;
        boolean execute = (isLiving && health < 20) || onFire;
        return lvl * (execute ? 10 : 5);
    }

    private double sharpnessScore(ItemStack stack, boolean onFire) {
        if (!AttributeSwapConfig.enchantSharpness) return 0;
        int lvl = EnchantUtil.level(stack, Enchantments.SHARPNESS);
        if (lvl <= 0) return 0;
        double base = (1 + 0.5 * (lvl - 1)) * 3;
        return onFire ? base * 1.5 : base;
    }

    private double smiteScore(ItemStack stack, boolean undead, boolean onFire) {
        if (!AttributeSwapConfig.enchantSmite || !undead) return 0;
        int lvl = EnchantUtil.level(stack, Enchantments.SMITE);
        if (lvl <= 0) return 0;
        double base = lvl * 5;
        return onFire ? base * 1.5 : base;
    }

    private double baneScore(ItemStack stack, boolean arthropod, boolean onFire) {
        if (!AttributeSwapConfig.enchantBaneOfArthropods || !arthropod) return 0;
        int lvl = EnchantUtil.level(stack, Enchantments.BANE_OF_ARTHROPODS);
        if (lvl <= 0) return 0;
        double base = lvl * 5;
        return onFire ? base * 1.5 : base;
    }

    private double sweepingScore(ItemStack stack) {
        if (!AttributeSwapConfig.enchantSweepingEdge) return 0;
        int lvl = EnchantUtil.level(stack, Enchantments.SWEEPING_EDGE);
        return lvl > 0 ? lvl * 3 : 0;
    }

    private double impalingScore(ItemStack stack, boolean aquatic) {
        if (!AttributeSwapConfig.enchantImpaling || !aquatic) return 0;
        int lvl = EnchantUtil.level(stack, Enchantments.IMPALING);
        return lvl > 0 ? lvl * 5 : 0;
    }

    private double breachScore(ItemStack stack, boolean isLiving, double armor) {
        if (!AttributeSwapConfig.enchantBreach || !isLiving || armor <= 0) return 0;
        int lvl = EnchantUtil.level(stack, Enchantments.BREACH);
        return lvl > 0 ? lvl * armor * 0.3 : 0;
    }

    private double densityScore(ItemStack stack, boolean falling) {
        if (!AttributeSwapConfig.enchantDensity || !falling) return 0;
        int lvl = EnchantUtil.level(stack, Enchantments.DENSITY);
        return lvl > 0 ? 50 + lvl * minecraft.player.fallDistance * 2 : 0;
    }

    private double windBurstScore(ItemStack stack, boolean falling) {
        if (!AttributeSwapConfig.enchantWindBurst || !falling) return 0;
        int lvl = EnchantUtil.level(stack, Enchantments.WIND_BURST);
        return lvl > 0 ? lvl * 20 : 0;
    }

    private double maceScore(ItemStack stack, boolean falling) {
        if (!AttributeSwapConfig.regularMace || !falling) return 0;
        return stack.getItem() instanceof MaceItem ? 40 : 0;
    }

    private boolean hasFireProtectionArmor(LivingEntity entity) {
        for (EquipmentSlot slot : EquipmentSlotGroup.ARMOR) {
            ItemStack stack = entity.getEquippedStack(slot);
            if (stack.isEmpty()) continue;
            if (EnchantUtil.level(stack, Enchantments.FIRE_PROTECTION) > 0) return true;
        }
        return false;
    }
}
