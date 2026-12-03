package com.leclowndu93150.thaumaturge.network;

import com.leclowndu93150.thaumaturge.TTIds;
import net.minecraft.core.BlockPos;
import com.leclowndu93150.thaumaturge.port.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.port.StreamCodec;
import com.leclowndu93150.thaumaturge.port.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record ClientboundTubeCreakPayload(BlockPos pos) implements CustomPacketPayload {
    public static final Type<ClientboundTubeCreakPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(TTIds.MODID, "tube_creak"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundTubeCreakPayload> STREAM_CODEC =
            StreamCodec.composite(
                    com.leclowndu93150.thaumaturge.port.PortCodecs.BLOCK_POS, ClientboundTubeCreakPayload::pos, ClientboundTubeCreakPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
