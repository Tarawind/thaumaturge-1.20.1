package com.leclowndu93150.thaumaturge.network;

import com.leclowndu93150.thaumaturge.TTIds;
import net.minecraft.core.BlockPos;
import com.leclowndu93150.thaumaturge.port.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.port.ByteBufCodecs;
import com.leclowndu93150.thaumaturge.port.StreamCodec;
import com.leclowndu93150.thaumaturge.port.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record ClientboundTubeVentPayload(BlockPos pos, int color) implements CustomPacketPayload {
    public static final Type<ClientboundTubeVentPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(TTIds.MODID, "tube_vent"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundTubeVentPayload> STREAM_CODEC =
            StreamCodec.composite(
                    com.leclowndu93150.thaumaturge.port.PortCodecs.BLOCK_POS,
                    ClientboundTubeVentPayload::pos,
                    ByteBufCodecs.INT,
                    ClientboundTubeVentPayload::color,
                    ClientboundTubeVentPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
