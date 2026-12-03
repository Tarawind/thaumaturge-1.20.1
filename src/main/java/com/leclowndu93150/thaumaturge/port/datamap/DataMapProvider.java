package com.leclowndu93150.thaumaturge.port.datamap;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import org.jspecify.annotations.Nullable;

/**
 * Writes the mod's data maps as datapack json. Keys are holder references, item instances or tags, so each one is
 * resolved to the registry id (or {@code #tag}) the loader reads back; without that every entry collapsed onto
 * {@code minecraft:air} and the shipped maps carried a single meaningless value.
 */
public abstract class DataMapProvider implements DataProvider {

    private final PackOutput output;
    private final CompletableFuture<HolderLookup.Provider> lookupProvider;
    private final List<Pending> pending = new ArrayList<>();

    protected DataMapProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        this.output = output;
        this.lookupProvider = lookupProvider;
    }

    protected abstract void gather(HolderLookup.Provider provider);

    public <R, V> Builder<V, R> builder(DataMapType<R, V> type) {
        Builder<V, R> builder = new Builder<>(type);
        pending.add(new Pending(type, builder.additions));
        return builder;
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public CompletableFuture<?> run(CachedOutput cache) {
        return lookupProvider.thenCompose(provider -> {
            gather(provider);
            List<CompletableFuture<?>> writes = new ArrayList<>();
            for (Pending entry : pending) {
                DataMapType type = entry.type;
                Registry registry = BuiltInRegistries.REGISTRY.get(type.registry.location());
                if (registry == null) {
                    continue;
                }
                JsonObject values = new JsonObject();
                for (Addition addition : entry.additions) {
                    String key = keyId(registry, addition.key);
                    if (key == null) {
                        continue;
                    }
                    JsonElement encoded = (JsonElement) type.codec
                            .encodeStart(JsonOps.INSTANCE, addition.value)
                            .result()
                            .orElse(null);
                    if (encoded == null) {
                        continue;
                    }
                    JsonElement existing = values.get(key);
                    if (!addition.replace && existing != null && existing.isJsonArray() && encoded.isJsonArray()) {
                        // Several entries under one key accumulate, the way a second add call on the same key does:
                        // one iron ore can drop more than one kind of nugget.
                        JsonArray merged = new JsonArray();
                        existing.getAsJsonArray().forEach(merged::add);
                        encoded.getAsJsonArray().forEach(merged::add);
                        values.add(key, merged);
                    } else {
                        values.add(key, encoded);
                    }
                }
                JsonObject root = new JsonObject();
                root.add("values", values);
                Path path = output.getOutputFolder()
                        .resolve("data/" + type.id.getNamespace() + "/data_maps/" + type.registryPath() + "/"
                                + type.id.getPath() + ".json");
                writes.add(DataProvider.saveStable(cache, root, path));
            }
            return CompletableFuture.allOf(writes.toArray(new CompletableFuture[0]));
        });
    }

    /** The key a loader can read back: a tag as {@code #id}, otherwise the registry id of the referenced value. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static @Nullable String keyId(Registry<?> registry, Object key) {
        if (key instanceof TagKey<?> tag) {
            return "#" + tag.location();
        }
        // Providers hand over the mod's deferred holders, plain items or blocks, and vanilla holders; all of them
        // have to end up as the registry id the loader reads back.
        Object resolved = key;
        if (!(resolved instanceof Holder<?>) && resolved instanceof Supplier<?> supplier) {
            resolved = supplier.get();
        }
        if (resolved instanceof Holder<?> holder) {
            return holder.unwrapKey()
                    .map(ResourceKey::location)
                    .map(ResourceLocation::toString)
                    .orElse(null);
        }
        if (resolved instanceof ResourceKey<?> resourceKey) {
            return resourceKey.location().toString();
        }
        if (resolved instanceof ResourceLocation location) {
            return location.toString();
        }
        if (resolved == null) {
            return null;
        }
        return Optional.ofNullable(((Registry) registry).getKey(resolved))
                .map(ResourceLocation::toString)
                .orElse(null);
    }

    private record Addition(Object key, Object value, boolean replace) {}

    private record Pending(DataMapType<?, ?> type, List<Addition> additions) {}

    public class Builder<V, R> {
        private final DataMapType<R, V> type;
        private final List<Addition> additions = new ArrayList<>();

        Builder(DataMapType<R, V> type) {
            this.type = type;
        }

        public Builder<V, R> add(Object key, V value, boolean replace) {
            additions.add(new Addition(key, value, replace));
            return this;
        }
    }
}
