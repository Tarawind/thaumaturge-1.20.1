package com.leclowndu93150.thaumaturge.port.loot;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.storage.loot.Serializer;

/**
 * Bridges the 1.21 {@link MapCodec} shaped loot serializers onto the 1.20.1 {@link Serializer} interface, so the
 * ported condition and number-provider types keep their JSON shape.
 */
public final class PortSerializers {

    private PortSerializers() {}

    public static <T> Serializer<T> of(MapCodec<T> codec) {
        return new Serializer<T>() {
            @Override
            public void serialize(JsonObject json, T value, JsonSerializationContext ctx) {
                codec.codec()
                        .encodeStart(JsonOps.INSTANCE, value)
                        .result()
                        .filter(JsonObject.class::isInstance)
                        .map(JsonObject.class::cast)
                        .ifPresent(encoded -> encoded.entrySet().forEach(entry -> json.add(entry.getKey(), entry.getValue())));
            }

            @Override
            public T deserialize(JsonObject json, JsonDeserializationContext ctx) {
                return codec.codec()
                        .parse(JsonOps.INSTANCE, json)
                        .result()
                        .orElseThrow(() -> new JsonParseException("Could not parse " + json));
            }
        };
    }
}
