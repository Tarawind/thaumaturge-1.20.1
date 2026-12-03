package com.leclowndu93150.thaumaturge.port.datamap;

import java.util.ArrayList;
import java.util.List;

public final class DataMapRegistry {

    private static final List<DataMapType<?, ?>> TYPES = new ArrayList<>();

    private DataMapRegistry() {
    }

    public static void register(DataMapType<?, ?> type) {
        if (!TYPES.contains(type)) {
            TYPES.add(type);
        }
    }

    public static List<DataMapType<?, ?>> types() {
        return TYPES;
    }
}
