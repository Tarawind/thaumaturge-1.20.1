package com.leclowndu93150.thaumaturge.port;

import java.util.List;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

public final class DataComponentMap implements Iterable<TypedDataComponent<?>> {

    public static final DataComponentMap EMPTY = new DataComponentMap(Map.of());

    private final Map<DataComponentType<?>, Object> values;

    private DataComponentMap(Map<DataComponentType<?>, Object> values) {
        this.values = values;
    }

    @SuppressWarnings("unchecked")
    public <T> T get(DataComponentType<T> type) {
        return (T) values.get(type);
    }

    public <T> T getOrDefault(DataComponentType<T> type, T fallback) {
        T value = get(type);
        return value == null ? fallback : value;
    }

    public boolean has(DataComponentType<?> type) {
        return values.containsKey(type);
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public Iterator<TypedDataComponent<?>> iterator() {
        List<TypedDataComponent<?>> typed = new ArrayList<>(values.size());
        for (Map.Entry<DataComponentType<?>, Object> entry : values.entrySet()) {
            typed.add(new TypedDataComponent(entry.getKey(), entry.getValue()));
        }
        return typed.iterator();
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private final Map<DataComponentType<?>, Object> values = new LinkedHashMap<>();

        public <T> Builder put(DataComponentType<T> type, T value) {
            values.put(type, value);
            return this;
        }

        public DataComponentMap build() {
            return new DataComponentMap(new LinkedHashMap<>(values));
        }
    }
}
