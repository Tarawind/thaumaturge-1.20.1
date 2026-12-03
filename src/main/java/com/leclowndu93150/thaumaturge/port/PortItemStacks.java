package com.leclowndu93150.thaumaturge.port;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** 1.21 damages an item by slot; 1.20.1 takes a callback, so the slot is broadcast from it. */
public final class PortItemStacks {
    private PortItemStacks() {}

    public static void hurtAndBreak(ItemStack stack, int amount, LivingEntity entity, EquipmentSlot slot) {
        stack.hurtAndBreak(amount, entity, broken -> broken.broadcastBreakEvent(slot));
    }

    /** 1.20.1 container helpers want a {@code NonNullList}. */
    public static net.minecraft.core.NonNullList<ItemStack> asSlots(java.util.List<ItemStack> items) {
        net.minecraft.core.NonNullList<ItemStack> slots =
                net.minecraft.core.NonNullList.withSize(items.size(), ItemStack.EMPTY);
        for (int i = 0; i < items.size(); i++) {
            slots.set(i, items.get(i));
        }
        return slots;
    }

    /** 1.21's {@code ItemStack#hashItemAndComponents}: a stable hash of the item and its data tag. */
    public static int hash(ItemStack stack) {
        return 31 * net.minecraft.world.item.Item.getId(stack.getItem())
                + java.util.Objects.hashCode(stack.getTag());
    }
}
