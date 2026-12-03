package com.leclowndu93150.thaumaturge.port;

import com.mojang.serialization.Codec;
import java.util.LinkedHashMap;
import java.util.Map;

public final class DataComponentPredicate {

    public static final DataComponentPredicate EMPTY = new DataComponentPredicate(Map.of());

    public static final Codec<DataComponentPredicate> CODEC = Codec.unit(EMPTY);
    public static final StreamCodec<net.minecraft.network.FriendlyByteBuf, DataComponentPredicate> STREAM_CODEC =
            StreamCodec.unit(EMPTY);

    private final Map<DataComponentType<?>, Object> expected;

    private DataComponentPredicate(Map<DataComponentType<?>, Object> expected) {
        this.expected = expected;
    }

    public boolean matches(DataComponentMap map) {
        for (Map.Entry<DataComponentType<?>, Object> entry : expected.entrySet()) {
            if (!java.util.Objects.equals(map.get(entry.getKey()), entry.getValue())) {
                return false;
            }
        }
        return true;
    }

    /** 1.21's {@code DataComponentPredicate#test(ItemStack)}. */
    public boolean test(net.minecraft.world.item.ItemStack stack) {
        for (Map.Entry<DataComponentType<?>, Object> entry : expected.entrySet()) {
            if (!testOne(stack, entry.getKey(), entry.getValue())) {
                return false;
            }
        }
        return true;
    }

    private static <T> boolean testOne(
            net.minecraft.world.item.ItemStack stack, DataComponentType<T> type, Object value) {
        return java.util.Objects.equals(PortComponents.get(stack, type), value);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private final Map<DataComponentType<?>, Object> expected = new LinkedHashMap<>();

        public <T> Builder expect(DataComponentType<T> type, T value) {
            expected.put(type, value);
            return this;
        }

        public DataComponentPredicate build() {
            return new DataComponentPredicate(new LinkedHashMap<>(expected));
        }
    }
}
