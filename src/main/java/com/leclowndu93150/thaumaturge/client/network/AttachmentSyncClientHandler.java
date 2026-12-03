package com.leclowndu93150.thaumaturge.client.network;

import com.leclowndu93150.thaumaturge.network.ClientboundAttachmentSyncPayload;
import com.leclowndu93150.thaumaturge.port.IPayloadContext;
import com.leclowndu93150.thaumaturge.port.attachment.AttachmentSync;
import com.leclowndu93150.thaumaturge.port.attachment.AttachmentType;
import com.leclowndu93150.thaumaturge.port.attachment.PortAttachments;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

/** Stores a server-sent attachment value on the client entity the renderer will read it from. */
public final class AttachmentSyncClientHandler {

    private AttachmentSyncClientHandler() {
    }

    public static void handle(ClientboundAttachmentSyncPayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            Level level = Minecraft.getInstance().level;
            if (level == null) {
                return;
            }
            Entity entity = level.getEntity(payload.entityId());
            if (entity == null) {
                return;
            }
            AttachmentType<?> type = PortAttachments.byName(payload.attachmentType());
            if (type == null) {
                return;
            }
            if (!payload.present()) {
                PortAttachments.remove(entity, type);
                return;
            }
            Object value;
            try {
                value = AttachmentSync.decode(type, payload.data(), level.registryAccess());
            } catch (RuntimeException error) {
                // A bad value must not take the connection down; the renderer keeps the default. Logged at debug: a
                // codec mismatch would otherwise repeat silently on every change of that attachment.
                com.leclowndu93150.thaumaturge.Thaumaturge.LOGGER.debug(
                        "Could not decode synced attachment {} for entity {}",
                        payload.attachmentType(),
                        payload.entityId(),
                        error);
                return;
            }
            if (value != null) {
                PortAttachments.setRaw(entity, type, value);
            }
        });
    }
}
