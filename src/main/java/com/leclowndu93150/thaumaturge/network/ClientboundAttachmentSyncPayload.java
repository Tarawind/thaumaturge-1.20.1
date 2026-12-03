package com.leclowndu93150.thaumaturge.network;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.port.CustomPacketPayload;
import com.leclowndu93150.thaumaturge.port.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.port.StreamCodec;

/**
 * One attachment value for one entity, encoded with the attachment type's own stream codec. 1.21 gets this from
 * NeoForge's automatic attachment synchronization; the 1.20.1 port has to ship the value itself. Sent when a synced
 * attachment changes and once for every synced value when a player starts tracking the entity (or joins, respawns or
 * changes dimension, which is the same problem for the player's own entity).
 *
 * <p>{@code present} is false when the attachment was removed: the client must drop its copy instead of decoding data.
 */
public record ClientboundAttachmentSyncPayload(int entityId, String attachmentType, byte[] data, boolean present)
        implements CustomPacketPayload {

    public static final Type<ClientboundAttachmentSyncPayload> TYPE = new Type<>(TTIds.rl("attachment_sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundAttachmentSyncPayload> STREAM_CODEC =
            StreamCodec.of(
                    (buf, payload) -> {
                        buf.writeVarInt(payload.entityId());
                        buf.writeUtf(payload.attachmentType(), 64);
                        buf.writeBoolean(payload.present());
                        buf.writeByteArray(payload.data());
                    },
                    // Same order as the writer: present comes before the bytes it describes.
                    buf -> {
                        int entityId = buf.readVarInt();
                        String attachmentType = buf.readUtf(64);
                        boolean present = buf.readBoolean();
                        return new ClientboundAttachmentSyncPayload(
                                entityId, attachmentType, buf.readByteArray(), present);
                    });

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
