package com.leclowndu93150.thaumaturge.port;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;

/**
 * 1.20.1 has no {@code EntityTypeTags.UNDEAD}; the smite-sensitive tag is the same set of mobs, so it stands in.
 */
public final class PortTags {

    public static final TagKey<EntityType<?>> UNDEAD =
            TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("minecraft", "sensitive_to_smite"));

    private PortTags() {}
}
