package com.leclowndu93150.thaumaturge.content.particle;

import com.leclowndu93150.thaumaturge.port.PortParticleOptions;
import com.leclowndu93150.thaumaturge.registry.TTParticles;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import com.leclowndu93150.thaumaturge.port.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.port.ByteBufCodecs;
import com.leclowndu93150.thaumaturge.port.StreamCodec;

public record WispParticleOptions(int entityId) implements PortParticleOptions {
    public static final MapCodec<WispParticleOptions> CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(Codec.INT.fieldOf("entity_id").forGetter(WispParticleOptions::entityId))
                    .apply(instance, WispParticleOptions::new));

    public static final int NO_ENTITY = -1;

    public static final StreamCodec<RegistryFriendlyByteBuf, WispParticleOptions> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_INT, WispParticleOptions::entityId, WispParticleOptions::new);

    @Override
    public ParticleType<?> getType() {
        return TTParticles.WISP.get();
    }
}
