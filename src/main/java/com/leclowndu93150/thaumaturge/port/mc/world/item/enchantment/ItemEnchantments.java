package com.leclowndu93150.thaumaturge.port.mc.world.item.enchantment;

import com.mojang.serialization.Codec;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;

/**
 * 1.20.1 stores item enchantments as a bare {@code Map<Enchantment, Integer>} (see {@code ItemStack#getEnchantments}).
 * 1.20.5 replaced that with this value type so the map can be a data component, and the ported code uses its API, so the
 * type lives here. Holders are canonical because they come from the registry, which keeps the component comparison cheap.
 */
public final class ItemEnchantments {

    public static final ItemEnchantments EMPTY = new ItemEnchantments(Map.of());

    private static final Codec<Map<ResourceKey<Enchantment>, Integer>> KEY_MAP_CODEC =
            Codec.unboundedMap(ResourceKey.codec(Registries.ENCHANTMENT), Codec.INT);

    public static final Codec<ItemEnchantments> CODEC =
            KEY_MAP_CODEC.xmap(ItemEnchantments::fromKeys, ItemEnchantments::keyMap);

    private final Map<Holder<Enchantment>, Integer> enchantments;

    private ItemEnchantments(Map<Holder<Enchantment>, Integer> enchantments) {
        this.enchantments = enchantments;
    }

    /** Enchantments are a static registry in 1.20.1, so ids resolve straight back to their canonical holders. */
    private static ItemEnchantments fromKeys(Map<ResourceKey<Enchantment>, Integer> keys) {
        Map<Holder<Enchantment>, Integer> resolved = new LinkedHashMap<>();
        keys.forEach((key, level) -> BuiltInRegistries.ENCHANTMENT
                .getHolder(key)
                .ifPresent(holder -> resolved.put(holder, level)));
        return resolved.isEmpty() ? EMPTY : new ItemEnchantments(Collections.unmodifiableMap(resolved));
    }

    private Map<ResourceKey<Enchantment>, Integer> keyMap() {
        if (enchantments.isEmpty()) {
            return Map.of();
        }
        Map<ResourceKey<Enchantment>, Integer> keys = new LinkedHashMap<>();
        enchantments.forEach((holder, level) -> holder.unwrapKey().ifPresent(key -> keys.put(key, level)));
        return keys;
    }

    public int getLevel(Holder<Enchantment> enchantment) {
        return enchantments.getOrDefault(enchantment, 0);
    }

    public Set<Holder<Enchantment>> keySet() {
        return enchantments.keySet();
    }

    public Set<Map.Entry<Holder<Enchantment>, Integer>> entrySet() {
        return enchantments.entrySet();
    }

    public boolean isEmpty() {
        return enchantments.isEmpty();
    }

    public int size() {
        return enchantments.size();
    }

    @Override
    public boolean equals(@Nullable Object other) {
        return other instanceof ItemEnchantments that && enchantments.equals(that.enchantments);
    }

    @Override
    public int hashCode() {
        return enchantments.hashCode();
    }

    @Override
    public String toString() {
        return "ItemEnchantments" + enchantments;
    }

    public static final class Mutable {

        private final Map<Holder<Enchantment>, Integer> enchantments;

        public Mutable(ItemEnchantments source) {
            this.enchantments = new LinkedHashMap<>(source.enchantments);
        }

        public int getLevel(Holder<Enchantment> enchantment) {
            return enchantments.getOrDefault(enchantment, 0);
        }

        public void set(Holder<Enchantment> enchantment, int level) {
            if (level <= 0) {
                enchantments.remove(enchantment);
            } else {
                enchantments.put(enchantment, level);
            }
        }

        public void upgrade(Holder<Enchantment> enchantment, int level) {
            set(enchantment, Math.max(getLevel(enchantment), level));
        }

        public void remove(Holder<Enchantment> enchantment) {
            enchantments.remove(enchantment);
        }

        public boolean isEmpty() {
            return enchantments.isEmpty();
        }

        public ItemEnchantments toImmutable() {
            return enchantments.isEmpty() ? EMPTY : new ItemEnchantments(Map.copyOf(enchantments));
        }
    }
}
