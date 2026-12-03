package com.leclowndu93150.thaumaturge.port;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * 1.20.1 has no loot-table registry: tables are plain resource files addressed by {@link ResourceLocation}. 1.21
 * added {@code Registries.LOOT_TABLE} and keys them by a {@link ResourceKey}. The resource path is identical in both
 * versions, so a registry key with 1.21's id keeps the existing codecs and NBT format working; anything that actually
 * resolves a table must use {@link ResourceKey#location()}.
 */
public final class PortLootTables {
    public static final ResourceKey<Registry<LootTable>> REGISTRY =
            ResourceKey.createRegistryKey(new ResourceLocation("minecraft", "loot_table"));

    private PortLootTables() {}

    public static ResourceKey<LootTable> key(ResourceLocation id) {
        return ResourceKey.create(REGISTRY, id);
    }
}
