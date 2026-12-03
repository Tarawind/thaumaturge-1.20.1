package com.leclowndu93150.thaumaturge.port;

import com.mojang.serialization.Codec;
import net.minecraft.client.Minecraft;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderOwner;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryManager;
import net.minecraftforge.server.ServerLifecycleHooks;

/**
 * 1.21 hands out a {@code Registry} reference that lives for the life of the game. 1.20.1 only exposes registries through
 * a {@link RegistryAccess}, so the current one is looked up at the call: the running server when there is one, otherwise
 * the client level. Every caller asks for one of the mod's own static registries, which Forge publishes into both
 * accesses once registries are built.
 *
 * <p>There is deliberately no fallback here: before a level exists Forge's static registries are not vanilla
 * {@link Registry} instances at all. Code that has to encode or decode a registry object without a level (datapack
 * generation) uses {@link #staticCodec(ResourceKey)} instead.
 */
public final class PortRegistryAccess {
    private PortRegistryAccess() {}

    /**
     * Registry access of the datapack reload that is currently running. Recipes are decoded while the server is still
     * being built, so there is no server to ask and on a dedicated server no client either; the reload's own access is
     * the only complete one at that moment, and it is exactly what {@link RecipeDecode} captured.
     */
    @Nullable
    private static volatile RegistryAccess reloadAccess;

    public static void setReloadAccess(@Nullable RegistryAccess access) {
        reloadAccess = access;
    }

    public static <T> Registry<T> registry(ResourceKey<? extends Registry<T>> key) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        RegistryAccess access = forgeAware(server != null ? server.registryAccess() : reloadOrClientAccess());
        // Datapack registries (aspects, research, spell parts) live in the level's RegistryAccess. The mod's own
        // static registries (seal, spell_fx, spell_behavior, spell_action) are Forge registries instead, and Forge
        // does not publish those through RegistryAccess on 1.20.1, so they get a snapshot view over the Forge data.
        return access.registry(key).orElseGet(() -> forgeView(key));
    }

    private static final java.util.Map<ResourceKey<?>, Registry<?>> FORGE_VIEWS = new java.util.concurrent.ConcurrentHashMap<>();

    private static <T> Registry<T> forgeView(ResourceKey<? extends Registry<T>> key) {
        @SuppressWarnings("unchecked")
        Registry<T> cached = (Registry<T>) FORGE_VIEWS.get(key);
        if (cached != null) {
            return cached;
        }
        Registry<T> view = buildForgeView(key);
        // A view built before Forge has populated the registry is empty and frozen, so caching it would hide every
        // entry added afterwards. Only a populated view is kept; an empty one is rebuilt on the next call.
        if (!view.keySet().isEmpty()) {
            Registry<?> raced = FORGE_VIEWS.putIfAbsent(key, view);
            if (raced != null) {
                @SuppressWarnings("unchecked")
                Registry<T> existing = (Registry<T>) raced;
                return existing;
            }
        }
        return view;
    }

    private static <T> Registry<T> buildForgeView(ResourceKey<? extends Registry<T>> key) {
        IForgeRegistry<T> forge = RegistryManager.ACTIVE.getRegistry(key);
        if (forge == null) {
            throw new IllegalStateException("No registry " + key.location());
        }
        net.minecraft.core.MappedRegistry<T> view =
                new net.minecraft.core.MappedRegistry<>(key, com.mojang.serialization.Lifecycle.stable());
        for (T value : forge) {
            ResourceLocation id = forge.getKey(value);
            if (id != null) {
                view.register(ResourceKey.create(key, id), value, com.mojang.serialization.Lifecycle.stable());
            }
        }
        view.freeze();
        return view;
    }

    /**
     * Wraps a plain {@link RegistryAccess} so lookups of the mod's Forge registries resolve too. Codecs applied with
     * {@code RegistryOps} (recipe network encoding, payload encoding) ask the access for every registry they mention;
     * the level's access only knows vanilla and datapack registries, so without this wrapper those codecs fail with
     * {@code Can't access registry thaumaturge:aspect} and the client is dropped on join.
     */
    public static RegistryAccess forgeAware(RegistryAccess base) {
        if (base instanceof ForgeAwareAccess) {
            return base;
        }
        // Deliberately not cached: the wrapper holds its delegate, so a cache keyed weakly by that delegate would keep
        // its own key alive, and every RegistryAccess ever wrapped - including each world's datapack access - would
        // stay resident for the life of the game. The wrapper is a two-field view, so making one per call is cheap.
        return new ForgeAwareAccess(base);
    }

    private static final class ForgeAwareAccess implements RegistryAccess {
        private final RegistryAccess base;

        private ForgeAwareAccess(RegistryAccess base) {
            this.base = base;
        }

        @Override
        @SuppressWarnings("unchecked")
        public <E> Optional<Registry<E>> registry(ResourceKey<? extends Registry<? extends E>> key) {
            Optional<Registry<E>> found = base.registry(key);
            if (found.isPresent()) {
                return found;
            }
            return Optional.ofNullable((Registry<E>) forgeViewOrNull((ResourceKey<? extends Registry<?>>) key));
        }

        @Override
        public java.util.stream.Stream<RegistryEntry<?>> registries() {
            return base.registries();
        }

        @Override
        public String toString() {
            return "ForgeAwareRegistryAccess[" + base + "]";
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static Registry<?> forgeViewOrNull(ResourceKey<? extends Registry<?>> key) {
        ResourceKey raw = key;
        return RegistryManager.ACTIVE.getRegistry(raw) == null ? null : forgeView(raw);
    }

    private static RegistryAccess reloadOrClientAccess() {
        RegistryAccess reload = reloadAccess;
        return reload != null ? reload : clientAccess();
    }

    private static RegistryAccess clientAccess() {
        if (!FMLEnvironment.dist.isClient()) {
            throw new IllegalStateException("No registry access available outside the client");
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null || minecraft.level == null) {
            // Asking for a registry from the main menu used to fail with a bare NullPointerException; say what is
            // actually missing so the caller knows it ran before a level existed.
            throw new IllegalStateException("No registry access available before a level is loaded");
        }
        return minecraft.level.registryAccess();
    }

    /**
     * Name codec for one of the mod's static registries, for code that runs without a level - datapack generation,
     * which encodes registry entries before any {@link RegistryAccess} exists. A 1.20.1 static registry is a Forge
     * registry rather than a vanilla {@link Registry}, so it exposes the equivalent codec through
     * {@code IForgeRegistry#getCodec()}.
     */
    public static <T> Codec<T> staticCodec(ResourceKey<? extends Registry<T>> key) {
        return RegistryManager.ACTIVE.getRegistry(key).getCodec();
    }

    /**
     * Holder for an entry of one of the mod's static registries, without needing a level - datapack generation
     * writes references to them before any {@code RegistryAccess} exists.
     */
    public static <T> Holder<T> staticHolder(
            ResourceKey<? extends Registry<T>> key, ResourceLocation id) {
        IForgeRegistry<T> registry = RegistryManager.ACTIVE.getRegistry(key);
        Optional<Holder<T>> existing = registry.getHolder(id);
        if (existing.isPresent()) {
            return existing.get();
        }
        T value = registry.getValue(id);
        if (value == null) {
            throw new IllegalStateException("No entry " + id + " in " + key.location());
        }
        // During datagen the registry is populated but its holder map is not built yet; a stand-alone reference
        // keyed by the entry's id is what the writers need (it encodes as that id and carries the value).
        Holder.Reference<T> holder =
                Holder.Reference.createStandAlone(new HolderOwner<T>() {}, ResourceKey.create(key, id));
        holder.bindValue(value);
        return holder;
    }

    /** Holder codec for a static registry, usable where no {@code RegistryOps} exists (datapack generation). */
    public static <T> Codec<Holder<T>> staticHolderCodec(ResourceKey<? extends Registry<T>> key) {
        return ResourceLocation.CODEC.xmap(
                id -> staticHolder(key, id),
                holder -> holder.unwrapKey()
                        .orElseThrow(() -> new IllegalStateException("Unkeyed holder in " + key.location()))
                        .location());
    }
}
