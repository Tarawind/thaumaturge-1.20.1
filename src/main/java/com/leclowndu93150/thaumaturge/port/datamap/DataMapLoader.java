package com.leclowndu93150.thaumaturge.port.datamap;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.leclowndu93150.thaumaturge.TTIds;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import com.leclowndu93150.thaumaturge.Thaumaturge;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraftforge.common.MinecraftForge;

public class DataMapLoader extends SimpleJsonResourceReloadListener {

    private static final Gson GSON = new GsonBuilder().create();
    private final net.minecraft.core.RegistryAccess registryAccess;
    /** Client reloads must not fire the server-reload event: nothing server-side is being updated. */
    private final boolean notify;

    public DataMapLoader(net.minecraft.core.RegistryAccess registryAccess) {
        this(registryAccess, true);
    }

    public DataMapLoader(net.minecraft.core.RegistryAccess registryAccess, boolean notify) {
        super(GSON, "data_maps");
        this.registryAccess = registryAccess;
        this.notify = notify;
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    protected void apply(Map<ResourceLocation, JsonElement> jsons, ResourceManager resourceManager,
            ProfilerFiller profiler) {
        if (jsons.isEmpty()) {
            Thaumaturge.LOGGER.warn("Data map reload received no files at all; falling back to the ones inside the jar");
            loadBundled();
            return;
        }
        Thaumaturge.LOGGER.info("Data map reload received {} files", jsons.size());
        Set<net.minecraft.resources.ResourceKey<? extends Registry<?>>> touched = new HashSet<>();
        for (DataMapType<?, ?> type : DataMapRegistry.types()) {
            String path = type.registryPath() + "/" + type.id.getPath();
            Map<Object, Object> loaded = new HashMap<>();
            Map<Object, Object> tagLoaded = new HashMap<>();
            Map<Object, Object> pendingLoaded = new HashMap<>();
            boolean found = false;
            String lastError = null;
            for (Map.Entry<ResourceLocation, JsonElement> entry : jsons.entrySet()) {
                if (!entry.getKey().getPath().equals(path)) {
                    continue;
                }
                found = true;
                String error = read((DataMapType) type, entry.getValue(), loaded, tagLoaded, pendingLoaded);
                if (error != null && lastError == null) {
                    lastError = error;
                }
            }
            if (!found) {
                // Report the expected location: a data map that ships a file but never matches its registry path is
                // invisible otherwise, and every reader silently sees an empty map. A type with no file at all is
                // legitimate, so this stays at info.
                Thaumaturge.LOGGER.info(
                        "Data map {} expects {} but no shipped file matches; shipped files: {}",
                        type.id,
                        path,
                        jsons.keySet().stream()
                                .filter(id -> id.getNamespace().equals(type.id.getNamespace()))
                                .map(ResourceLocation::getPath)
                                .sorted()
                                .toList());
            }
            if (found) {
                if (loaded.isEmpty() && pendingLoaded.isEmpty() && lastError != null) {
                    Thaumaturge.LOGGER.warn("Data map {} loaded 0 entries: {}", type.id, lastError);
                } else if (loaded.isEmpty() && pendingLoaded.isEmpty()) {
                    Thaumaturge.LOGGER.info("Data map {} declares no entries", type.id);
                } else {
                    Thaumaturge.LOGGER.info(
                            "Data map {} loaded {} entries, {} keys and {} tags deferred until the registries are complete",
                            type.id,
                            loaded.size(),
                            pendingLoaded.size(),
                            tagLoaded.size());
                }
                ((DataMapType) type).setValues((Map) loaded);
                ((DataMapType) type).setPendingKeys((Map) pendingLoaded);
                ((DataMapType) type).setTagValues((Map) tagLoaded);
                touched.add(type.registry);
            }
        }
        if (notify) {
            for (net.minecraft.resources.ResourceKey<? extends Registry<?>> key : touched) {
                MinecraftForge.EVENT_BUS.post(
                        new DataMapsUpdatedEvent(key, DataMapsUpdatedEvent.UpdateCause.SERVER_RELOAD));
            }
        }
    }

    /**
     * Reads the data map files the mod ships straight out of the jar.
     *
     * <p>The client reload hook has been observed handing the listener an empty file map, which left every client
     * reader - the JEI categories, tooltips, the goggles readouts - with empty maps even though the files ship inside
     * the jar. Reading them from the classpath cannot miss them. Returns how many types received values.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static int loadBundled() {
        DataMapInit.ensureTypesRegistered();
        int filled = 0;
        for (DataMapType<?, ?> raw : DataMapRegistry.types()) {
            String path = "data/" + TTIds.MODID + "/data_maps/" + raw.registryPath() + "/" + raw.id.getPath()
                    + ".json";
            InputStream stream = DataMapLoader.class.getClassLoader().getResourceAsStream(path);
            if (stream == null) {
                continue;
            }
            try (InputStream in = stream) {
                JsonElement json = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8));
                Map<Object, Object> loaded = new HashMap<>();
                Map<Object, Object> tagLoaded = new HashMap<>();
                Map<Object, Object> pendingLoaded = new HashMap<>();
                String error = read((DataMapType) raw, json, loaded, tagLoaded, pendingLoaded);
                if (loaded.isEmpty() && pendingLoaded.isEmpty() && error != null) {
                    Thaumaturge.LOGGER.warn("Bundled data map {} read nothing: {}", raw.id, error);
                    continue;
                }
                ((DataMapType) raw).setValues((Map) loaded);
                ((DataMapType) raw).setPendingKeys((Map) pendingLoaded);
                ((DataMapType) raw).setTagValues((Map) tagLoaded);
                filled++;
            } catch (Exception failure) {
                Thaumaturge.LOGGER.warn("Bundled data map {} could not be read", raw.id, failure);
            }
        }
        Thaumaturge.LOGGER.info("Bundled data maps loaded: {} types filled from the jar", filled);
        return filled;
    }

    /** Fills {@code out} from one data map file and returns the first decode error, or null when every value parsed. */
    @SuppressWarnings("unchecked")
    private static <R, V> String read(
            DataMapType<R, V> type,
            JsonElement json,
            Map<Object, Object> out,
            Map<Object, Object> tagOut,
            Map<Object, Object> pendingOut) {
        if (!json.isJsonObject()) {
            return "file is not an object";
        }
        Registry<R> registry = type.registryOrNull();
        JsonObject object = json.getAsJsonObject();
        JsonElement values = object.get("values");
        if (values == null || !values.isJsonObject()) {
            return "no \"values\" object";
        }
        String firstError = null;
        int tagEntries = 0;
        // Tag keys are written as "#namespace:path" and apply to every member of the tag. They are collected first so an
        // explicit entry for an item always wins over a tag that also covers it, which is the order 1.21 applies.
        for (Map.Entry<String, JsonElement> entry : values.getAsJsonObject().entrySet()) {
            String rawKey = entry.getKey();
            boolean tagKey = rawKey.startsWith("#");
            ResourceLocation id = ResourceLocation.tryParse(tagKey ? rawKey.substring(1) : rawKey);
            if (id == null) {
                continue;
            }
            JsonElement value = entry.getValue();
            // A removal/replace wrapper is written as {"replace": true, "value": ...}. Unwrapping on "value" alone ate the
            // real value of every data map whose own shape has a "value" field (the biome aura modifiers), so the wrapper
            // is only recognised by "replace".
            if (value.isJsonObject() && value.getAsJsonObject().has("replace")) {
                value = value.getAsJsonObject().get("value");
            }
            if (value == null || value.isJsonNull()) {
                continue;
            }
            DataResult<V> decoded = type.codec.parse(JsonOps.INSTANCE, value);
            V parsed = decoded.result().orElse(null);
            if (parsed == null) {
                if (firstError == null) {
                    firstError = rawKey + ": " + decoded.error().map(error -> error.message()).orElse("decode failed");
                }
                continue;
            }
            if (!tagKey) {
                R key = registry == null ? null : registry.get(id);
                if (key != null) {
                    out.put(key, parsed);
                } else if (registry == null || registry.keySet().isEmpty() || !registry.keySet().contains(id)) {
                    // The registry may not be loaded yet (a datapack registry) or the id may simply be absent; either way
                    // the key is kept so a later lookup against the finished registries can still use it.
                    pendingOut.put(id, parsed);
                }
                continue;
            }
            tagEntries++;
            net.minecraft.tags.TagKey<R> tag =
                    net.minecraft.tags.TagKey.create((net.minecraft.resources.ResourceKey<? extends Registry<R>>)
                            (net.minecraft.resources.ResourceKey<?>) registry.key(), id);
            // The tag reload runs after this one, so members are only knowable later; the type resolves them on its
            // first lookup and lets explicit entries win.
            tagOut.put(tag, parsed);
        }
        if (tagEntries > 0) {
            Thaumaturge.LOGGER.info("Data map {}: {} tag entries deferred to first lookup", type.id, tagEntries);
        }
        return firstError;
    }
}
