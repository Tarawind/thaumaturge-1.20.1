package com.leclowndu93150.thaumaturge.network;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.content.aspect.AspectIndexEvents;
import com.leclowndu93150.thaumaturge.port.CustomPacketPayload;
import com.leclowndu93150.thaumaturge.port.IPayloadContext;
import com.leclowndu93150.thaumaturge.port.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.port.StreamCodec;
import net.minecraft.server.level.ServerPlayer;

/**
 * The client asks for the aspect index once it is actually in play. The server must not push it from
 * {@code PlayerLoggedInEvent}: the client is still in the LOGIN phase there and Forge aborts the connection with
 * "Invalid packet received, aborting connection".
 */
public record ServerboundAspectIndexRequestPayload() implements CustomPacketPayload {
    public static final Type<ServerboundAspectIndexRequestPayload> TYPE =
            new Type<>(TTIds.rl("aspect_index_request"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ServerboundAspectIndexRequestPayload> STREAM_CODEC =
            StreamCodec.unit(new ServerboundAspectIndexRequestPayload());

    public static void handle(ServerboundAspectIndexRequestPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                AspectIndexEvents.sendTo(player);
            }
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
