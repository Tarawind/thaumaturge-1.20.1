package com.leclowndu93150.thaumaturge.port;

import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;

/**
 * 1.20.1 particles carry their own {@code writeToNetwork}/{@code getDeserializer} instead of a shared
 * {@code ParticleTypes.STREAM_CODEC}. Every port particle type is registered here with the codec it was built from, so
 * the options classes can take both methods from one place.
 */
public final class PortParticles {

    private static final Map<ParticleType<?>, StreamCodec<? super RegistryFriendlyByteBuf, ?>> CODECS =
            new IdentityHashMap<>();

    /** Writes the particle type, then its body. */
    public static final StreamCodec<RegistryFriendlyByteBuf, ParticleOptions> STREAM_CODEC = StreamCodec.of(
            (buf, options) -> {
                buf.writeVarInt(BuiltInRegistries.PARTICLE_TYPE.getId(options.getType()));
                options.writeToNetwork(buf);
            },
            buf -> {
                ParticleType<?> type = buf.readById(BuiltInRegistries.PARTICLE_TYPE);
                return decodeBody(new RegistryFriendlyByteBuf(buf, null), type);
            });

    private PortParticles() {}

    public static void register(ParticleType<?> type, StreamCodec<? super RegistryFriendlyByteBuf, ?> codec) {
        CODECS.put(type, codec);
    }

    /** Writes only the body, for options that already know their type. */
    public static void encode(FriendlyByteBuf buf, ParticleOptions options) {
        StreamCodec<RegistryFriendlyByteBuf, ParticleOptions> codec = codec(options.getType());
        codec.encode(wrap(buf), options);
    }

    @SuppressWarnings("unchecked")
    public static <T extends ParticleOptions> ParticleOptions.Deserializer<T> deserializer(ParticleType<?> type) {
        return new ParticleOptions.Deserializer<T>() {
            @Override
            public T fromNetwork(ParticleType<T> ignored, FriendlyByteBuf buf) {
                return (T) decodeBody(wrap(buf), type);
            }

            @Override
            public T fromCommand(ParticleType<T> ignored, com.mojang.brigadier.StringReader reader) {
                throw new UnsupportedOperationException("particle options have no command form");
            }
        };
    }

    @SuppressWarnings("unchecked")
    private static ParticleOptions decodeBody(FriendlyByteBuf buf, ParticleType<?> type) {
        StreamCodec<RegistryFriendlyByteBuf, ParticleOptions> codec =
                (StreamCodec<RegistryFriendlyByteBuf, ParticleOptions>) CODECS.get(type);
        if (codec != null) {
            return codec.decode(wrap(buf));
        }
        // Vanilla types (flame, particle types with options, ...) know their own network form; without this fallback
        // every vanilla particle sent from the server was dropped with "No particle codec registered".
        ParticleType<ParticleOptions> raw = (ParticleType<ParticleOptions>) type;
        return raw.getDeserializer().fromNetwork(raw, buf);
    }

    @SuppressWarnings("unchecked")
    private static StreamCodec<RegistryFriendlyByteBuf, ParticleOptions> codec(ParticleType<?> type) {
        StreamCodec<RegistryFriendlyByteBuf, ParticleOptions> codec =
                (StreamCodec<RegistryFriendlyByteBuf, ParticleOptions>) CODECS.get(type);
        if (codec == null) {
            throw new IllegalArgumentException("No particle codec registered for " + type);
        }
        return codec;
    }

    static RegistryFriendlyByteBuf wrap(FriendlyByteBuf buf) {
        return buf instanceof RegistryFriendlyByteBuf registryBuf ? registryBuf : new RegistryFriendlyByteBuf(buf, null);
    }
}
