package com.leclowndu93150.thaumaturge.port.attachment;

import com.leclowndu93150.thaumaturge.network.ClientboundAttachmentSyncPayload;
import com.leclowndu93150.thaumaturge.port.NetworkCore;
import com.leclowndu93150.thaumaturge.port.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.port.StreamCodec;
import io.netty.buffer.Unpooled;
import javax.annotation.Nullable;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

/**
 * Carries {@link AttachmentType}s that declare a stream codec to the clients that need them.
 *
 * <p>NeoForge synchronizes such attachments automatically. In 1.20.1 the port stores attachments in its own bag, so
 * the value has to be encoded and sent here: when it changes ({@link #broadcast}) and when a player starts tracking the
 * entity, joins, respawns or changes dimension ({@link #sendAll}). Without this, client readers such as the donator
 * cape layer, the champion trait visuals and the hover discharge particles only ever saw the default value.
 */
public final class AttachmentSync {

    private AttachmentSync() {
    }

    /** Sends a changed attachment to the clients tracking the holder, honouring the type's own recipient predicate. */
    public static <T> void broadcast(Entity holder, AttachmentType<T> type, T value) {
        if (holder.level().isClientSide()) {
            return;
        }
        try {
            // A null value is a removal, which the payload carries as present=false.
            send(holder, type, value == null ? null : encode(type, value, holder.level().registryAccess()), null);
        } catch (RuntimeException error) {
            // A value the codec refuses must not take down the tick that changed it; the client keeps the old one.
            com.leclowndu93150.thaumaturge.Thaumaturge.LOGGER.warn(
                    "Could not sync attachment {} of {}", type.name(), holder, error);
        }
    }

    /** Sends every synced value the target currently carries, for a client that has just started seeing it. */
    public static void sendAll(ServerPlayer to, Entity target) {
        Level level = target.level();
        if (level.isClientSide()) {
            return;
        }
        for (AttachmentType<?> type : PortAttachments.syncableTypes()) {
            try {
                Object value = PortAttachments.getIfPresent(target, cast(type));
                if (value == null) {
                    continue;
                }
                byte[] data = encode(cast(type), value, level.registryAccess());
                if (data != null) {
                    send(target, type, data, to);
                }
            } catch (RuntimeException error) {
                // One broken codec must not abort the snapshot for every other attachment the entity carries.
                com.leclowndu93150.thaumaturge.Thaumaturge.LOGGER.warn(
                        "Could not send attachment {} of {} to {}", type.name(), target, to, error);
            }
        }
    }

    /** One payload build and one receiver decision for both the change path and the initial snapshot. */
    private static void send(Entity holder, AttachmentType<?> type, @Nullable byte[] data, @Nullable ServerPlayer only) {
        ClientboundAttachmentSyncPayload payload = new ClientboundAttachmentSyncPayload(
                holder.getId(), type.name(), data == null ? new byte[0] : data, data != null);
        AttachmentType.SyncHandler recipients = type.syncHandler();
        if (only != null) {
            if (recipients == null || recipients.test(holder, only)) {
                NetworkCore.sendToPlayer(only, payload);
            }
            return;
        }
        if (recipients == null) {
            NetworkCore.sendToTrackingEntityAndSelf(holder, payload);
            return;
        }
        if (holder.level() instanceof net.minecraft.server.level.ServerLevel level) {
            for (ServerPlayer player : level.players()) {
                if (recipients.test(holder, player)) {
                    NetworkCore.sendToPlayer(player, payload);
                }
            }
        }
    }

    /** Encodes a value with the type's stream codec; null when the type is not networked. */
    @SuppressWarnings("unchecked")
    @Nullable
    public static <T> byte[] encode(AttachmentType<T> type, T value, RegistryAccess registries) {
        Object codec = type.syncCodec();
        if (value == null || !(codec instanceof StreamCodec<?, ?>)) {
            return null;
        }
        RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), registries);
        try {
            ((StreamCodec<RegistryFriendlyByteBuf, T>) codec).encode(buf, value);
            byte[] data = new byte[buf.readableBytes()];
            buf.readBytes(data);
            return data;
        } finally {
            buf.release();
        }
    }

    /** Decodes bytes produced by {@link #encode}; null when the type is not networked or the bytes are bad. */
    @SuppressWarnings("unchecked")
    @Nullable
    public static Object decode(AttachmentType<?> type, byte[] data, RegistryAccess registries) {
        Object codec = type.syncCodec();
        if (!(codec instanceof StreamCodec<?, ?> raw)) {
            return null;
        }
        RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.wrappedBuffer(data), registries);
        try {
            return ((StreamCodec<RegistryFriendlyByteBuf, Object>) raw).decode(buf);
        } finally {
            buf.release();
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> AttachmentType<T> cast(AttachmentType<?> type) {
        return (AttachmentType<T>) type;
    }
}
