package com.leclowndu93150.thaumaturge.port.datamap;

import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

public class AdvancedDataMapType<R, V, RM extends DataMapValueRemover<R, V>> extends DataMapType<R, V> {

    private AdvancedDataMapType(ResourceLocation id, ResourceKey<? extends Registry<R>> registry, Codec<V> codec) {
        super(id, registry, codec);
    }

    public static <R, V, RM extends DataMapValueRemover<R, V>> Builder<R, V, RM> builder(ResourceLocation id,
            ResourceKey<? extends Registry<R>> registry, Codec<V> codec, Object... unused) {
        return new Builder<>(new AdvancedDataMapType<R, V, RM>(id, registry, codec));
    }

    public static class Builder<R, V, RM extends DataMapValueRemover<R, V>> {
        private final AdvancedDataMapType<R, V, RM> type;

        Builder(AdvancedDataMapType<R, V, RM> type) {
            this.type = type;
        }

        public Builder<R, V, RM> merger(DataMapMerger<R, V> merger) {
            return this;
        }

        public Builder<R, V, RM> remover(Codec<RM> codec) {
            return this;
        }

        public Builder<R, V, RM> synced(Codec<V> codec, boolean mandatory) {
            return this;
        }

        public AdvancedDataMapType<R, V, RM> build() {
            DataMapRegistry.register(type);
            return type;
        }
    }
}
