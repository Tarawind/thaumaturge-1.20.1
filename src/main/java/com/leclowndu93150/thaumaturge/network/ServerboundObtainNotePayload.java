package com.leclowndu93150.thaumaturge.network;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.content.research.note.ResearchNotes;
import com.leclowndu93150.thaumaturge.port.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.port.ByteBufCodecs;
import com.leclowndu93150.thaumaturge.port.StreamCodec;
import com.leclowndu93150.thaumaturge.port.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import com.leclowndu93150.thaumaturge.port.IPayloadContext;

public record ServerboundObtainNotePayload(ResourceLocation entry, int ordinal) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ServerboundObtainNotePayload> TYPE =
            new CustomPacketPayload.Type<>(TTIds.rl("obtain_note"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ServerboundObtainNotePayload> STREAM_CODEC =
            StreamCodec.composite(
                    com.leclowndu93150.thaumaturge.port.PortCodecs.RESOURCE_LOCATION,
                    ServerboundObtainNotePayload::entry,
                    ByteBufCodecs.VAR_INT,
                    ServerboundObtainNotePayload::ordinal,
                    ServerboundObtainNotePayload::new);

    public static void handle(ServerboundObtainNotePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                ResearchNotes.obtainNote(player, payload.entry(), payload.ordinal());
            }
        });
    }

    @Override
    public CustomPacketPayload.Type<ServerboundObtainNotePayload> type() {
        return TYPE;
    }
}
