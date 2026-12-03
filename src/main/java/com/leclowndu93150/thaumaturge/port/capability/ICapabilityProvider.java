package com.leclowndu93150.thaumaturge.port.capability;

public interface ICapabilityProvider<T, C, R> {
    R getCapability(T object, C context);
}
