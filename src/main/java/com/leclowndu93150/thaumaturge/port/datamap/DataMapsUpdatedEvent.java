package com.leclowndu93150.thaumaturge.port.datamap;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraftforge.eventbus.api.Event;

public class DataMapsUpdatedEvent extends Event {

    public enum UpdateCause {
        SERVER_RELOAD,
        SERVER_DATA_LOAD
    }

    private final ResourceKey<? extends Registry<?>> registryKey;
    private final UpdateCause cause;

    public DataMapsUpdatedEvent(ResourceKey<? extends Registry<?>> registryKey, UpdateCause cause) {
        this.registryKey = registryKey;
        this.cause = cause;
    }

    public ResourceKey<? extends Registry<?>> getRegistryKey() {
        return registryKey;
    }

    public UpdateCause getCause() {
        return cause;
    }
}
