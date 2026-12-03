package com.leclowndu93150.thaumaturge.port;

import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.common.crafting.conditions.ICondition;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraft.network.syncher.EntityDataSerializer;

public final class NeoForgeRegistries {

    private NeoForgeRegistries() {
    }

    public static final class Keys {

        public static final ResourceKey<Registry<Object>> ATTACHMENT_TYPES =
                ResourceKey.createRegistryKey(new ResourceLocation("thaumaturge", "attachment_types"));

        @SuppressWarnings("unchecked")
        public static final ResourceKey<Registry<Codec<? extends ICondition>>> CONDITION_CODECS =
                (ResourceKey) ResourceKey.createRegistryKey(new ResourceLocation("thaumaturge", "condition_codecs"));

        public static final ResourceKey<Registry<BiomeModifier>> BIOME_MODIFIERS =
                ForgeRegistries.Keys.BIOME_MODIFIERS;

        public static final ResourceKey<Registry<FluidType>> FLUID_TYPES = ForgeRegistries.Keys.FLUID_TYPES;

        public static final ResourceKey<Registry<EntityDataSerializer<?>>> ENTITY_DATA_SERIALIZERS =
                ForgeRegistries.Keys.ENTITY_DATA_SERIALIZERS;

        /** Parked: 1.20.1 has no ingredient-type registry, so this is a token key no registry reads. */
        @SuppressWarnings("unchecked")
        public static final ResourceKey<Registry<IForgeRegistry<?>>> INGREDIENT_TYPES =
                (ResourceKey) ResourceKey.createRegistryKey(new ResourceLocation("minecraft", "ingredient_type"));

        private Keys() {
        }
    }
}
