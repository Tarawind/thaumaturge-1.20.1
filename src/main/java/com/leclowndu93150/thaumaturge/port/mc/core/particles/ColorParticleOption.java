package com.leclowndu93150.thaumaturge.port.mc.core.particles;

import com.leclowndu93150.thaumaturge.port.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.port.StreamCodec;
import com.mojang.serialization.Codec;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.util.FastColor;

/**
 * 1.21 added a tinted particle option that any particle type can reuse; 1.20.1 only has per-effect options such as
 * {@code DustParticleOptions}. Same shape as the 1.21 class: the option carries its own type, so one class serves every
 * tinted effect and the stream form is just the colour.
 */
public record ColorParticleOption(ParticleType<ColorParticleOption> type, int color) implements ParticleOptions {

    @Override
    public void writeToNetwork(net.minecraft.network.FriendlyByteBuf buf) {
        buf.writeInt(color);
    }

    public static ColorParticleOption create(ParticleType<ColorParticleOption> type, int color) {
        return new ColorParticleOption(type, color);
    }

    public static ColorParticleOption create(
            ParticleType<ColorParticleOption> type, float red, float green, float blue) {
        return new ColorParticleOption(
                type,
                FastColor.ARGB32.color(
                        255, (int) (red * 255.0F), (int) (green * 255.0F), (int) (blue * 255.0F)));
    }

    public int getColor() {
        return color;
    }

    public float getRed() {
        return FastColor.ARGB32.red(color) / 255.0F;
    }

    public float getGreen() {
        return FastColor.ARGB32.green(color) / 255.0F;
    }

    public float getBlue() {
        return FastColor.ARGB32.blue(color) / 255.0F;
    }

    public float getAlpha() {
        return FastColor.ARGB32.alpha(color) / 255.0F;
    }

    @Override
    public ParticleType<?> getType() {
        return type;
    }

    @Override
    public String writeToString() {
        return type + " " + String.format("#%08X", color);
    }

    public static Codec<ColorParticleOption> codec(ParticleType<ColorParticleOption> type) {
        return Codec.INT.xmap(value -> new ColorParticleOption(type, value), ColorParticleOption::getColor);
    }

    public static StreamCodec<? super RegistryFriendlyByteBuf, ColorParticleOption> streamCodec(
            ParticleType<ColorParticleOption> type) {
        return StreamCodec.of(
                (buf, option) -> buf.writeInt(option.getColor()),
                buf -> new ColorParticleOption(type, buf.readInt()));
    }
}
