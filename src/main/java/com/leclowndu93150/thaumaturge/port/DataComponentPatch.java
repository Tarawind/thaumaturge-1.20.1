package com.leclowndu93150.thaumaturge.port;

import com.mojang.serialization.Codec;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public final class DataComponentPatch {

    public static final DataComponentPatch EMPTY = new DataComponentPatch(Map.of());

    public static final Codec<DataComponentPatch> CODEC = Codec.unit(EMPTY);
    public static final StreamCodec<net.minecraft.network.FriendlyByteBuf, DataComponentPatch> STREAM_CODEC =
            new StreamCodec<>() {
                @Override
                public DataComponentPatch decode(net.minecraft.network.FriendlyByteBuf buf) {
                    return EMPTY;
                }

                @Override
                public void encode(net.minecraft.network.FriendlyByteBuf buf, DataComponentPatch value) {
                }
            };

    private final Map<DataComponentType<?>, Optional<?>> changes;

    private DataComponentPatch(Map<DataComponentType<?>, Optional<?>> changes) {
        this.changes = changes;
    }

    @SuppressWarnings("unchecked")
    public <T> Optional<T> get(DataComponentType<T> type) {
        return (Optional<T>) changes.getOrDefault(type, Optional.empty());
    }

    public Map<DataComponentType<?>, Optional<?>> changes() {
        return changes;
    }

    /** Applies this patch to a fresh stack, standing in for the 1.21 {@code new ItemStack(holder, count, patch)}. */
    /** 1.21's {@code ItemStack#applyComponents}: merge this patch onto a stack in place. */
    @SuppressWarnings("unchecked")
    public void applyTo(ItemStack stack) {
        changes.forEach((type, value) -> {
            DataComponentType<Object> typed = (DataComponentType<Object>) type;
            if (value.isPresent()) {
                typed.set(stack, value.get());
            } else {
                typed.remove(stack);
            }
        });
    }

    public ItemStack applyTo(ItemLike item, int count) {
        ItemStack stack = new ItemStack(item, count);
        applyTo(stack);
        return stack;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private final Map<DataComponentType<?>, Optional<?>> changes = new LinkedHashMap<>();

        public <T> Builder set(DataComponentType<T> type, T value) {
            changes.put(type, Optional.ofNullable(value));
            return this;
        }

        public <T> Builder remove(DataComponentType<T> type) {
            changes.put(type, Optional.empty());
            return this;
        }

        public DataComponentPatch build() {
            return new DataComponentPatch(new LinkedHashMap<>(changes));
        }
    }
}
