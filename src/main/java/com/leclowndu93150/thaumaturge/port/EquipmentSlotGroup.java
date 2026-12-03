package com.leclowndu93150.thaumaturge.port;

import net.minecraft.world.entity.EquipmentSlot;

/**
 * 1.20.1 stand-in for {@code net.minecraft.world.entity.EquipmentSlotGroup} (1.20.5+): a named set of
 * equipment slots, mostly used to say "these modifiers apply on the head/mainhand/any slot".
 */
public enum EquipmentSlotGroup {
    ANY,
    MAINHAND,
    OFFHAND,
    HAND,
    FEET,
    LEGS,
    CHEST,
    HEAD,
    ARMOR,
    BODY;

    public static EquipmentSlotGroup bySlot(EquipmentSlot slot) {
        return switch (slot) {
            case MAINHAND -> MAINHAND;
            case OFFHAND -> OFFHAND;
            case FEET -> FEET;
            case LEGS -> LEGS;
            case CHEST -> CHEST;
            case HEAD -> HEAD;
        };
    }

    public boolean test(EquipmentSlot slot) {
        return switch (this) {
            case ANY -> true;
            case MAINHAND -> slot == EquipmentSlot.MAINHAND;
            case OFFHAND -> slot == EquipmentSlot.OFFHAND;
            case HAND -> slot.getType() == EquipmentSlot.Type.HAND;
            case ARMOR -> slot.getType() == EquipmentSlot.Type.ARMOR;
            case FEET -> slot == EquipmentSlot.FEET;
            case LEGS -> slot == EquipmentSlot.LEGS;
            case CHEST -> slot == EquipmentSlot.CHEST;
            case HEAD -> slot == EquipmentSlot.HEAD;
            case BODY -> false;
        };
    }
}
