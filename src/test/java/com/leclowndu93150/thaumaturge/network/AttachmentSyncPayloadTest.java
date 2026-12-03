package com.leclowndu93150.thaumaturge.network;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.leclowndu93150.thaumaturge.port.RegistryFriendlyByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.core.RegistryAccess;
import org.junit.jupiter.api.Test;

class AttachmentSyncPayloadTest {

    @Test
    void valueRoundTripsWithPresenceFlag() {
        // Multi-byte data: a one-byte array used to hide the writer and reader disagreeing about field order.
        ClientboundAttachmentSyncPayload payload =
                new ClientboundAttachmentSyncPayload(7, "donator_cape", new byte[] {1, 2, 3}, true);

        ClientboundAttachmentSyncPayload decoded = roundTrip(payload);

        assertEquals(7, decoded.entityId());
        assertEquals("donator_cape", decoded.attachmentType());
        assertTrue(decoded.present());
        assertArrayEquals(new byte[] {1, 2, 3}, decoded.data());
    }

    @Test
    void removalRoundTripsAsAbsentWithNoData() {
        ClientboundAttachmentSyncPayload payload =
                new ClientboundAttachmentSyncPayload(9, "mob_traits", new byte[0], false);

        ClientboundAttachmentSyncPayload decoded = roundTrip(payload);

        assertEquals(9, decoded.entityId());
        assertEquals("mob_traits", decoded.attachmentType());
        assertFalse(decoded.present());
        assertArrayEquals(new byte[0], decoded.data());
    }

    private static ClientboundAttachmentSyncPayload roundTrip(ClientboundAttachmentSyncPayload payload) {
        RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), RegistryAccess.EMPTY);
        try {
            ClientboundAttachmentSyncPayload.STREAM_CODEC.encode(buf, payload);
            return ClientboundAttachmentSyncPayload.STREAM_CODEC.decode(buf);
        } finally {
            buf.release();
        }
    }
}
