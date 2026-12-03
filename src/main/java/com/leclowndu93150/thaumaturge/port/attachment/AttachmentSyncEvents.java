package com.leclowndu93150.thaumaturge.port.attachment;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;

/**
 * Re-sends synced attachments to a client that has just started seeing the entity. The alternatives are one packet per
 * value on every change (which is already {@link AttachmentSync#broadcast}) plus this initial snapshot.
 */
public final class AttachmentSyncEvents {

    private AttachmentSyncEvents() {
    }

    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            AttachmentSync.sendAll(player, event.getTarget());
        }
    }

    /** The player's own entity is not "tracked" by itself, so login, respawn and dimension changes cover it. */
    public static void onSelfChanged(PlayerEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            AttachmentSync.sendAll(player, player);
        }
    }
}
