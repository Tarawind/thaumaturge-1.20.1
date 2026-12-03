package com.leclowndu93150.thaumaturge.network;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.content.research.PlayerKnowledge;
import com.leclowndu93150.thaumaturge.port.CustomPacketPayload;
import com.leclowndu93150.thaumaturge.port.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.port.StreamCodec;

/** A full copy of the sender's research progress, sent whenever it changes and once on login. */
public record ClientboundKnowledgeSyncPayload(PlayerKnowledge knowledge) implements CustomPacketPayload {

    public static final Type<ClientboundKnowledgeSyncPayload> TYPE = new Type<>(TTIds.rl("knowledge_sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundKnowledgeSyncPayload> STREAM_CODEC =
            StreamCodec.composite(
                    PlayerKnowledge.STREAM_CODEC,
                    ClientboundKnowledgeSyncPayload::knowledge,
                    ClientboundKnowledgeSyncPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
