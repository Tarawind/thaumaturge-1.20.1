package com.leclowndu93150.thaumaturge.network.effect;

import com.leclowndu93150.thaumaturge.TTIds;
import net.minecraft.core.BlockPos;
import com.leclowndu93150.thaumaturge.port.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.port.ByteBufCodecs;
import com.leclowndu93150.thaumaturge.port.StreamCodec;
import com.leclowndu93150.thaumaturge.port.CustomPacketPayload;

public record ClientboundBoreDigPayload(BlockPos target, int boreEntityId, BlockPos borePos, int delay)
        implements CustomPacketPayload {
    public static final Type<ClientboundBoreDigPayload> TYPE = new Type<>(TTIds.rl("bore_dig"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundBoreDigPayload> STREAM_CODEC =
            StreamCodec.composite(
                    com.leclowndu93150.thaumaturge.port.PortCodecs.BLOCK_POS,
                    ClientboundBoreDigPayload::target,
                    ByteBufCodecs.VAR_INT,
                    ClientboundBoreDigPayload::boreEntityId,
                    com.leclowndu93150.thaumaturge.port.PortCodecs.BLOCK_POS,
                    ClientboundBoreDigPayload::borePos,
                    ByteBufCodecs.VAR_INT,
                    ClientboundBoreDigPayload::delay,
                    ClientboundBoreDigPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
