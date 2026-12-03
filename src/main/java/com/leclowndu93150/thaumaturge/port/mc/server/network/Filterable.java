package com.leclowndu93150.thaumaturge.port.mc.server.network;

/** 1.21 shim: a value with an unfiltered and a filtered form. 1.20.1 has no chat filtering here. */
public record Filterable<T>(T raw, T filtered) {

    public static <T> Filterable<T> passThrough(T value) {
        return new Filterable<>(value, value);
    }

    public T get(boolean filter) {
        return filter ? filtered : raw;
    }

    public T getRaw() {
        return raw;
    }
}
