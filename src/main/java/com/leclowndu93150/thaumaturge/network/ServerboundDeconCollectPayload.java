package com.leclowndu93150.thaumaturge.network;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.content.research.decon.BlockEntityDeconstructionTable;
import com.leclowndu93150.thaumaturge.content.research.decon.MenuDeconstructionTable;
import net.minecraft.core.BlockPos;
import com.leclowndu93150.thaumaturge.port.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.port.StreamCodec;
import com.leclowndu93150.thaumaturge.port.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import com.leclowndu93150.thaumaturge.port.IPayloadContext;

public record ServerboundDeconCollectPayload(BlockPos pos) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ServerboundDeconCollectPayload> TYPE =
            new CustomPacketPayload.Type<>(TTIds.rl("decon_collect"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ServerboundDeconCollectPayload> STREAM_CODEC =
            StreamCodec.composite(
                    com.leclowndu93150.thaumaturge.port.PortCodecs.BLOCK_POS, ServerboundDeconCollectPayload::pos, ServerboundDeconCollectPayload::new);

    public static void handle(ServerboundDeconCollectPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            BlockEntityDeconstructionTable table =
                    BlockMenuGuard.target(context, payload.pos(), MenuDeconstructionTable.class);
            if (table != null) {
                table.collect((ServerPlayer) context.player());
            }
        });
    }

    @Override
    public CustomPacketPayload.Type<ServerboundDeconCollectPayload> type() {
        return TYPE;
    }
}
