package com.leclowndu93150.thaumaturge.port.datamap;

import net.minecraft.core.RegistryAccess;

/**
 * The registry access data maps resolve their keys and tags against.
 *
 * <p>A data map file is read before the datapack registries it may point into exist: biomes, trim materials and the
 * mod's own aspect registry are loaded by the same reload that reads the data maps, and the access handed to
 * {@code AddReloadListenerEvent} predates that load. Keys and tags are therefore resolved lazily, when something first
 * reads the map during play, and this holder carries whichever access is current by then. It is updated on every
 * reload and every server start; a newer access simply invalidates the resolved cache.
 */
public final class DataMapRegistries {

    private static volatile RegistryAccess current;

    private DataMapRegistries() {
    }

    public static RegistryAccess get() {
        return current;
    }

    public static void set(RegistryAccess access) {
        if (access != null) {
            current = access;
        }
    }
}
