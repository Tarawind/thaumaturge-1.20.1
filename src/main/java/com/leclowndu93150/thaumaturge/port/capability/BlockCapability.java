package com.leclowndu93150.thaumaturge.port.capability;

import net.minecraft.resources.ResourceLocation;

public final class BlockCapability<T, C> {

    public final ResourceLocation id;
    public final Class<T> type;

    private BlockCapability(ResourceLocation id, Class<T> type) {
        this.id = id;
        this.type = type;
    }

    public static <T, C> BlockCapability<T, C> createSided(ResourceLocation id, Class<T> type) {
        return new BlockCapability<>(id, type);
    }

    public static <T> BlockCapability<T, Void> create(ResourceLocation id, Class<T> type) {
        return new BlockCapability<>(id, type);
    }

    /** 1.21's {@code BlockCapability#createVoid}: a block capability with no context. */
    public static <T> BlockCapability<T, Void> createVoid(ResourceLocation id, Class<T> type) {
        return new BlockCapability<>(id, type);
    }
}
