package com.leclowndu93150.thaumaturge.port.datamap;

import com.mojang.serialization.Codec;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;

public class DataMapType<R, V> {

    public final ResourceLocation id;
    public final ResourceKey<? extends Registry<R>> registry;
    public final Codec<V> codec;
    /** Entries whose key was already in the registry when the file was read. */
    private final Map<R, V> values = new HashMap<>();
    /**
     * Entries whose registry did not exist yet: biomes, trim materials and the mod's aspect registry are datapack
     * registries loaded by the same reload that reads the data maps, so a key can only be resolved afterwards.
     */
    private final Map<ResourceLocation, V> pendingKeys = new LinkedHashMap<>();
    /** Values declared for a whole tag, equally unresolvable until the tag reload has run. */
    private final Map<TagKey<R>, V> tagValues = new LinkedHashMap<>();
    private Map<R, V> resolved;
    private RegistryAccess resolvedAgainst;

    protected DataMapType(ResourceLocation id, ResourceKey<? extends Registry<R>> registry, Codec<V> codec) {
        this.id = id;
        this.registry = registry;
        this.codec = codec;
    }

    public static <R, V> Builder<R, V> builder(ResourceLocation id, ResourceKey<? extends Registry<R>> registry,
            Codec<V> codec) {
        return new Builder<>(new DataMapType<>(id, registry, codec));
    }

    public V get(R key) {
        return resolved().get(key);
    }

    public V get(Holder<R> holder) {
        return resolved().get(holder.value());
    }

    /** Everything the map holds: deferred keys and tag members included, explicit entries winning. */
    public Map<R, V> values() {
        return resolved();
    }

    public void setValues(Map<R, V> loaded) {
        values.clear();
        values.putAll(loaded);
        resolved = null;
    }

    public void setPendingKeys(Map<ResourceLocation, V> loaded) {
        pendingKeys.clear();
        pendingKeys.putAll(loaded);
        resolved = null;
    }

    public void setTagValues(Map<TagKey<R>, V> loaded) {
        tagValues.clear();
        tagValues.putAll(loaded);
        resolved = null;
    }

    public int pendingKeyCount() {
        return pendingKeys.size();
    }

    /** The registry this map is keyed by, from the current access when the builtin one does not hold it. */
    @SuppressWarnings("unchecked")
    public Registry<R> registryOrNull() {
        Registry<R> target = (Registry<R>) BuiltInRegistries.REGISTRY.get(registry.location());
        if (target != null) {
            return target;
        }
        RegistryAccess access = DataMapRegistries.get();
        return access == null ? null : access.registry(registry).orElse(null);
    }

    @SuppressWarnings("unchecked")
    private Map<R, V> resolved() {
        RegistryAccess access = DataMapRegistries.get();
        Map<R, V> cache = resolved;
        if (cache != null && resolvedAgainst == access) {
            return cache;
        }
        Registry<R> target = registryOrNull();
        Map<R, V> merged = new HashMap<>();
        if (target != null && !tagValues.isEmpty()) {
            for (Map.Entry<TagKey<R>, V> entry : tagValues.entrySet()) {
                Optional<HolderSet.Named<R>> members = target.getTag(entry.getKey());
                if (members.isEmpty()) {
                    continue;
                }
                for (Holder<R> member : members.get()) {
                    merged.putIfAbsent(member.value(), entry.getValue());
                }
            }
        }
        if (target != null && !pendingKeys.isEmpty()) {
            for (Map.Entry<ResourceLocation, V> entry : pendingKeys.entrySet()) {
                R key = target.get(entry.getKey());
                if (key != null) {
                    merged.put(key, entry.getValue());
                }
            }
        }
        merged.putAll(values);
        resolved = merged;
        resolvedAgainst = access;
        return merged;
    }

    /** The folder a data map file lives in: the registry id without its namespace when that is minecraft. */
    public String registryPath() {
        ResourceLocation location = registry.location();
        return location.getNamespace().equals("minecraft")
                ? location.getPath()
                : location.getNamespace() + "/" + location.getPath();
    }

    public static class Builder<R, V> {
        protected final DataMapType<R, V> type;

        Builder(DataMapType<R, V> type) {
            this.type = type;
        }

        public Builder<R, V> synced(Codec<V> codec, boolean mandatory) {
            return this;
        }

        public DataMapType<R, V> build() {
            DataMapRegistry.register(type);
            return type;
        }
    }
}
