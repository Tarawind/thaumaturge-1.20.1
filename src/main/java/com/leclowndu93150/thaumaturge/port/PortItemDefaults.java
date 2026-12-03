package com.leclowndu93150.thaumaturge.port;

import com.leclowndu93150.thaumaturge.port.component.ItemAttributeModifiers;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * 1.21 lets datapack/registration code decorate {@code Item.Properties} with components and default
 * attribute modifiers. 1.20.1 has neither, so the values declared that way are parked here while the
 * item is built and looked up afterwards: attributes through Forge's {@code ItemAttributeModifierEvent}
 * and components as a fallback for {@link DataComponentType#get(ItemStack)}.
 */
public final class PortItemDefaults {

    private static final Map<Item.Properties, ItemAttributeModifiers> PENDING_ATTRIBUTES = new IdentityHashMap<>();
    private static final Map<Item.Properties, List<ComponentValue<?>>> PENDING_COMPONENTS = new IdentityHashMap<>();
    private static final Map<Item, ItemAttributeModifiers> ATTRIBUTES = new IdentityHashMap<>();
    private static final Map<Item, Map<DataComponentType<?>, Object>> COMPONENTS = new IdentityHashMap<>();

    private PortItemDefaults() {
    }

    public static Item.Properties attributes(Item.Properties properties, ItemAttributeModifiers modifiers) {
        PENDING_ATTRIBUTES.put(properties, modifiers);
        return properties;
    }

    public static <T> Item.Properties component(Item.Properties properties, DataComponentType<T> type, T value) {
        PENDING_COMPONENTS.computeIfAbsent(properties, k -> new ArrayList<>()).add(new ComponentValue<>(type, value));
        return properties;
    }

    private record ComponentValue<T>(DataComponentType<T> type, T value) {
    }

    /** Called once the item exists so the declarations follow it instead of the reused properties object. */
    public static void bind(Item item, Item.Properties properties) {
        ItemAttributeModifiers modifiers = PENDING_ATTRIBUTES.remove(properties);
        if (modifiers != null) {
            ATTRIBUTES.put(item, modifiers);
        }
        List<ComponentValue<?>> components = PENDING_COMPONENTS.remove(properties);
        if (components != null) {
            Map<DataComponentType<?>, Object> values = new IdentityHashMap<>();
            for (ComponentValue<?> entry : components) {
                values.put(entry.type(), entry.value());
            }
            COMPONENTS.put(item, values);
        }
    }

    public static ItemAttributeModifiers attributes(Item item) {
        return ATTRIBUTES.get(item);
    }

    @SuppressWarnings("unchecked")
    public static <T> T component(Item item, DataComponentType<T> type) {
        Map<DataComponentType<?>, Object> values = COMPONENTS.get(item);
        return values == null ? null : (T) values.get(type);
    }
}
