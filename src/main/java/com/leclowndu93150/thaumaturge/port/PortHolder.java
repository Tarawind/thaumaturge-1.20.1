package com.leclowndu93150.thaumaturge.port;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.ArmorMaterial;

/**
 * 1.21 passes holders around where 1.20.1 still works with the values themselves (attributes, sounds, materials). These
 * adapters keep the ported call sites readable instead of repeating the registry lookups.
 *
 * <p>Every adapter resolves the entry's own holder out of its registry, because holder identity is what 1.20.1 compares
 * in attribute maps, sound lookups and material checks. {@code Holder.direct(...)} builds a detached holder that is
 * equal to nothing else, so falling back to it is only correct for values that were never registered (a sound event or
 * material constructed at runtime) - those can never be matched against a registry holder anyway.
 */
public final class PortHolder {

    private static final Map<ArmorMaterial, Holder<ArmorMaterial>> MATERIALS = new ConcurrentHashMap<>();

    private PortHolder() {}

    public static Holder<Attribute> holder(Attribute attribute) {
        return registryHolder(BuiltInRegistries.ATTRIBUTE, attribute);
    }

    public static Holder<SoundEvent> holder(SoundEvent sound) {
        return registryHolder(BuiltInRegistries.SOUND_EVENT, sound);
    }

    /**
     * 1.20.1 has no armour-material registry at all (materials became data-driven in 1.20.5), so there is no registry
     * holder to hand out. The holder is cached per material instead: callers get the same instance every time, which is
     * what identity comparisons in armour logic need.
     */
    public static Holder<ArmorMaterial> holder(ArmorMaterial material) {
        return MATERIALS.computeIfAbsent(material, Holder::direct);
    }

    private static <T> Holder<T> registryHolder(Registry<T> registry, T value) {
        return registry.getResourceKey(value)
                .flatMap(registry::getHolder)
                .map(holder -> (Holder<T>) holder)
                .orElseGet(detached(value));
    }

    private static <T> Supplier<Holder<T>> detached(T value) {
        return () -> Holder.direct(value);
    }
}
