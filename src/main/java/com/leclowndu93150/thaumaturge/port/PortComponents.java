package com.leclowndu93150.thaumaturge.port;

import net.minecraft.world.item.ItemStack;

public final class PortComponents {

    private PortComponents() {
    }

    public static <T> T get(ItemStack stack, DataComponentType<T> type) {
        return type.get(stack);
    }

    public static <T> T getOrDefault(ItemStack stack, DataComponentType<T> type, T fallback) {
        return type.getOrDefault(stack, fallback);
    }

    public static <T> void set(ItemStack stack, DataComponentType<T> type, T value) {
        type.set(stack, value);
    }

    public static <T> boolean has(ItemStack stack, DataComponentType<T> type) {
        return type.has(stack);
    }

    public static <T> void remove(ItemStack stack, DataComponentType<T> type) {
        type.remove(stack);
    }
}
