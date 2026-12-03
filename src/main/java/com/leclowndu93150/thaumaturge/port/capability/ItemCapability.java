package com.leclowndu93150.thaumaturge.port.capability;

import net.minecraft.resources.ResourceLocation;

public final class ItemCapability<T, C> {

    public final ResourceLocation id;
    public final Class<T> type;

    private ItemCapability(ResourceLocation id, Class<T> type) {
        this.id = id;
        this.type = type;
    }

    public static <T> ItemCapability<T, Void> createVoid(ResourceLocation id, Class<T> type) {
        return new ItemCapability<>(id, type);
    }

    public static <T, C> ItemCapability<T, C> create(ResourceLocation id, Class<T> type) {
        return new ItemCapability<>(id, type);
    }
}
