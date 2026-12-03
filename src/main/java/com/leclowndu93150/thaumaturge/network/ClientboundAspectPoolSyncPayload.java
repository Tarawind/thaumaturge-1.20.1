package com.leclowndu93150.thaumaturge.network;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.content.research.pool.AspectPoolData;
import com.leclowndu93150.thaumaturge.port.CustomPacketPayload;
import com.leclowndu93150.thaumaturge.port.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.port.StreamCodec;

/** The player's aspect pool: which aspects they have discovered and how much of each. */
public record ClientboundAspectPoolSyncPayload(AspectPoolData pool) implements CustomPacketPayload {

    public static final Type<ClientboundAspectPoolSyncPayload> TYPE = new Type<>(TTIds.rl("aspect_pool_sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundAspectPoolSyncPayload> STREAM_CODEC =
            StreamCodec.composite(
                    AspectPoolData.STREAM_CODEC,
                    ClientboundAspectPoolSyncPayload::pool,
                    ClientboundAspectPoolSyncPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
