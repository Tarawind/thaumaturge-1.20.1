package com.leclowndu93150.thaumaturge.port;

import com.google.gson.JsonElement;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import javax.annotation.Nullable;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.RegistryOps;
import net.minecraftforge.event.AddReloadListenerEvent;

/**
 * 1.20.1 decodes recipe JSON without any registry context: {@code RecipeManager#fromJson} is static and is handed
 * nothing but the {@link com.google.gson.JsonObject}. The 1.21 recipe codecs the port keeps reference datapack
 * registries ({@code thaumaturge:aspect}, {@code thaumaturge:spell_part}, ...) through {@code RegistryFixedCodec},
 * which refuses to run on plain {@link JsonOps} - "Registry thaumaturge:aspect not found" is that refusal, not a
 * missing entry.
 *
 * <p>{@link AddReloadListenerEvent} is posted while the server is building the listener list, i.e. before the recipe
 * listener reads anything, and it carries the registry access of that same reload. Capturing it here gives the
 * decode side the equivalent of the {@code Registries} parameter the encode side already receives.
 */
public final class RecipeDecode {

    @Nullable
    private static volatile HolderLookup.Provider reloadRegistries;

    private RecipeDecode() {}

    public static void onAddReloadListener(AddReloadListenerEvent event) {
        reloadRegistries = event.getRegistryAccess();
        // Holder-resolving codecs (aspects, spell parts) ask PortRegistryAccess directly while this reload decodes
        // recipes, and that runs before any server or level exists.
        PortRegistryAccess.setReloadAccess(event.getRegistryAccess());
    }

    /** Ops for reading a recipe body; falls back to the running level for callers outside a datapack reload. */
    public static DynamicOps<JsonElement> ops() {
        HolderLookup.Provider provider = reloadRegistries;
        return RegistryOps.create(JsonOps.INSTANCE, provider != null ? provider : PortUtil.registries());
    }
}
