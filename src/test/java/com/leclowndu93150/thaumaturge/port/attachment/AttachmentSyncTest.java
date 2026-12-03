package com.leclowndu93150.thaumaturge.port.attachment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.leclowndu93150.thaumaturge.port.ByteBufCodecs;
import com.mojang.serialization.Codec;
import net.minecraft.core.RegistryAccess;
import org.junit.jupiter.api.Test;

class AttachmentSyncTest {

    @Test
    void booleanAttachmentRoundTripsThroughTheWireFormat() {
        AttachmentType<Boolean> type = AttachmentType.builder(() -> false)
                .serialize(Codec.BOOL)
                .sync(ByteBufCodecs.BOOL)
                .build();
        type.setName("test_cape");

        byte[] data = AttachmentSync.encode(type, true, RegistryAccess.EMPTY);

        assertNotNull(data);
        assertEquals(Boolean.TRUE, AttachmentSync.decode(type, data, RegistryAccess.EMPTY));
    }

    @Test
    void typeWithoutStreamCodecIsNotNetworked() {
        AttachmentType<Integer> local = AttachmentType.builder(() -> 0).build();
        local.setName("local");

        assertNull(AttachmentSync.encode(local, 3, RegistryAccess.EMPTY));
        assertNull(AttachmentSync.decode(local, new byte[] {0}, RegistryAccess.EMPTY));
    }
}
