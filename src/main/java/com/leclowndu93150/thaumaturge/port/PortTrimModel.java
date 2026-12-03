package com.leclowndu93150.thaumaturge.port;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * 1.20.1 keeps its trim model table in a package-private record inside {@code ItemModelGenerators}. Trim overlays are
 * generated from it during datagen, so the values are read once reflectively instead of being copied here.
 */
public final class PortTrimModel {

    private static final List<PortTrimModel> VANILLA = readVanilla();

    private final String name;
    private final float itemModelIndex;

    public PortTrimModel(String name, float itemModelIndex) {
        this.name = name;
        this.itemModelIndex = itemModelIndex;
    }

    public String name() {
        return name;
    }

    public float itemModelIndex() {
        return itemModelIndex;
    }

    /** The vanilla trim materials, in the order the vanilla model generator emits them. */
    public static List<PortTrimModel> vanilla() {
        return VANILLA;
    }

    private static List<PortTrimModel> readVanilla() {
        try {
            Field field = Class.forName("net.minecraft.data.models.ItemModelGenerators")
                    .getDeclaredField("GENERATED_TRIM_MODELS");
            field.setAccessible(true);
            List<?> raw = (List<?>) field.get(null);
            List<PortTrimModel> models = new ArrayList<>(raw.size());
            for (Object entry : raw) {
                Method name = entry.getClass().getMethod("name");
                Method index = entry.getClass().getMethod("itemModelIndex");
                models.add(new PortTrimModel((String) name.invoke(entry), ((Number) index.invoke(entry)).floatValue()));
            }
            return List.copyOf(models);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return List.of();
        }
    }
}
