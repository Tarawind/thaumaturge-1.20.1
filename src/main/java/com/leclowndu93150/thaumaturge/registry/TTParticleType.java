package com.leclowndu93150.thaumaturge.registry;

import com.leclowndu93150.thaumaturge.port.PortParticles;
import com.leclowndu93150.thaumaturge.port.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.port.StreamCodec;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.FriendlyByteBuf;

/**
 * Forge's 1.20.1 {@link ParticleType} already carries a codec ({@link #codec()} returns a {@link Codec}, not the 1.21
 * {@code MapCodec}) and a network deserializer, so a custom type just hands both to the super constructor.
 */
public final class TTParticleType<T extends ParticleOptions> extends ParticleType<T> {

    private final MapCodec<T> mapCodec;

    public TTParticleType(MapCodec<T> mapCodec, StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec) {
        super(false, new ParticleOptions.Deserializer<T>() {
            @Override
            public T fromNetwork(ParticleType<T> type, FriendlyByteBuf buf) {
                return streamCodec.decode(new RegistryFriendlyByteBuf(buf, null));
            }

            @Override
            public T fromCommand(ParticleType<T> type, com.mojang.brigadier.StringReader reader) {
                throw new UnsupportedOperationException("particle options have no command form");
            }
        });
        this.mapCodec = mapCodec;
        PortParticles.register(this, streamCodec);
    }

    @Override
    public Codec<T> codec() {
        return mapCodec.codec();
    }
}
