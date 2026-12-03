package com.leclowndu93150.thaumaturge.port;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

/**
 * 1.21 dropped {@code ParticleOptions#writeToString()}; 1.20.1 still declares it abstract, and every implementation
 * here would only repeat the particle type's registry name. 1.20.1 only uses it for command parsing, which the port's
 * particles never go through. The type and network methods come from the codec registered for the particle type.
 */
public interface PortParticleOptions extends ParticleOptions {

    @Override
    default void writeToNetwork(FriendlyByteBuf buf) {
        PortParticles.encode(buf, this);
    }

    @Override
    default String writeToString() {
        ResourceLocation id = BuiltInRegistries.PARTICLE_TYPE.getKey(getType());
        return id == null ? "unknown" : id.toString();
    }
}
