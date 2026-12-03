package com.leclowndu93150.thaumaturge.debug.network;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.debug.CodecRoundTrip;
import com.leclowndu93150.thaumaturge.debug.client.ClientPayloadApply;
import com.leclowndu93150.thaumaturge.port.CustomPacketPayload;
import com.leclowndu93150.thaumaturge.port.IPayloadContext;
import com.leclowndu93150.thaumaturge.port.NetworkCore;
import com.leclowndu93150.thaumaturge.port.PortCodecs;
import com.leclowndu93150.thaumaturge.port.PortUtil;
import com.leclowndu93150.thaumaturge.port.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.port.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/**
 * Asks the server to send one payload back, by id.
 *
 * <p>The client drives the payload-apply test this way because it is the side that has to observe the handler's
 * effect: it names the id, the server pushes a sample of it, and the client watches what changed.
 */
public record ServerboundPayloadProbePayload(ResourceLocation id) implements CustomPacketPayload {
    public static final Type<ServerboundPayloadProbePayload> TYPE = new Type<>(TTIds.rl("payload_probe"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ServerboundPayloadProbePayload> STREAM_CODEC =
            StreamCodec.composite(
                    PortCodecs.RESOURCE_LOCATION,
                    ServerboundPayloadProbePayload::id,
                    ServerboundPayloadProbePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ServerboundPayloadProbePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!PortUtil.flag(ClientPayloadApply.PROPERTY)) {
                return;
            }
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            // Only clientbound ids: pushing a serverbound payload would exercise no handler on the far side.
            if (!NetworkCore.isClientbound(payload.id())) {
                return;
            }
            CustomPacketPayload sample = CodecRoundTrip.sampleFor(payload.id());
            if (sample != null) {
                NetworkCore.sendToPlayer(player, sample);
            }
        });
    }
}
