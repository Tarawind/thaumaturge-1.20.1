package com.leclowndu93150.thaumaturge.registry;

import com.mojang.brigadier.StringReader;
import com.leclowndu93150.thaumaturge.port.RegistryFriendlyByteBuf;
import com.mojang.serialization.Codec;
import com.leclowndu93150.thaumaturge.port.mc.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.FriendlyByteBuf;

/** Particle type whose options are one ARGB colour, i.e. 1.21's {@code ColorParticleOption} family. */
public final class TTColorParticleType extends ParticleType<ColorParticleOption> {

    public TTColorParticleType() {
        // The deserializer has to know which type it is decoding for, but `this` is only usable once the super
        // constructor has returned; the anonymous instance defers that lookup to decode time.
        super(false, new ParticleOptions.Deserializer<ColorParticleOption>() {
            @Override
            public ColorParticleOption fromNetwork(ParticleType<ColorParticleOption> type, FriendlyByteBuf buf) {
                return new ColorParticleOption(type, buf.readInt());
            }

            @Override
            public ColorParticleOption fromCommand(ParticleType<ColorParticleOption> type, StringReader reader) {
                // Command form is unused for the tinted particles; keep a neutral colour rather than failing.
                return new ColorParticleOption(type, 0xFFFFFF);
            }
        });
    }

    @Override
    public Codec<ColorParticleOption> codec() {
        return ColorParticleOption.codec(this);
    }

    /** Network form, used by the port's particle payloads. */
    public com.leclowndu93150.thaumaturge.port.StreamCodec<? super RegistryFriendlyByteBuf, ColorParticleOption>
            streamCodec() {
        return ColorParticleOption.streamCodec(this);
    }
}
