package com.leclowndu93150.thaumaturge.port.data;

import net.minecraft.advancements.Advancement;
import net.minecraft.resources.ResourceLocation;

/**
 * 1.20.1 stand-in for the 1.20.2+ {@code AdvancementHolder}: an advancement with its id. The builder is kept because
 * 1.20.1 can only serialize an advancement from its builder, not from the built object.
 */
public record AdvancementHolder(ResourceLocation id, Advancement value, Advancement.Builder builder) {}
