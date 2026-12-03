package com.leclowndu93150.thaumaturge.port.datamap.builtin;

import com.mojang.serialization.Codec;

public record FurnaceFuel(int burnTime) {

    public static final Codec<FurnaceFuel> CODEC =
            Codec.INT.xmap(FurnaceFuel::new, FurnaceFuel::burnTime);
}
