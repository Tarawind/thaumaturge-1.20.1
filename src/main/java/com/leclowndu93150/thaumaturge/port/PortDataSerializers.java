package com.leclowndu93150.thaumaturge.port;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.syncher.EntityDataSerializer;

/** 1.20.1 builds entity data serializers from an encoder/decoder pair rather than a stream codec. */
public final class PortDataSerializers {
    private PortDataSerializers() {}

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static <T> EntityDataSerializer<T> forValueType(StreamCodec<?, T> codec) {
        StreamCodec raw = codec;
        return EntityDataSerializer.simple(
                (buf, value) -> raw.encode(buf, value),
                buf -> (T) raw.decode(buf));
    }
}
