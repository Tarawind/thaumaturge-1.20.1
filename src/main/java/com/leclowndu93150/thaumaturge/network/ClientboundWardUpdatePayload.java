package com.leclowndu93150.thaumaturge.network;

import com.leclowndu93150.thaumaturge.TTIds;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import com.leclowndu93150.thaumaturge.port.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.port.ByteBufCodecs;
import com.leclowndu93150.thaumaturge.port.StreamCodec;
import com.leclowndu93150.thaumaturge.port.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record ClientboundWardUpdatePayload(BlockPos pos, Optional<UUID> owner) implements CustomPacketPayload {
    public static final Type<ClientboundWardUpdatePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(TTIds.MODID, "ward_update"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundWardUpdatePayload> STREAM_CODEC =
            StreamCodec.composite(
                    com.leclowndu93150.thaumaturge.port.PortCodecs.BLOCK_POS,
                    ClientboundWardUpdatePayload::pos,
                    ByteBufCodecs.optional(com.leclowndu93150.thaumaturge.port.PortCodecs.UUID),
                    ClientboundWardUpdatePayload::owner,
                    ClientboundWardUpdatePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
