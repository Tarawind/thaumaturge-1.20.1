package com.leclowndu93150.thaumaturge.port.datamap;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

@FunctionalInterface
public interface DataMapMerger<R, V> {
    V merge(Registry<R> registry, ResourceKey<R> firstKey, V firstValue, ResourceKey<R> secondKey, V secondValue);
}
