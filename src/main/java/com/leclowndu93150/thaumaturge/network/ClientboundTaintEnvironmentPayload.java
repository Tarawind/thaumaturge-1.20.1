package com.leclowndu93150.thaumaturge.network;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.port.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.port.ByteBufCodecs;
import com.leclowndu93150.thaumaturge.port.StreamCodec;
import com.leclowndu93150.thaumaturge.port.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record ClientboundTaintEnvironmentPayload(float pressure) implements CustomPacketPayload {
    public static final Type<ClientboundTaintEnvironmentPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(TTIds.MODID, "taint_environment"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundTaintEnvironmentPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.FLOAT,
                    ClientboundTaintEnvironmentPayload::pressure,
                    ClientboundTaintEnvironmentPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
