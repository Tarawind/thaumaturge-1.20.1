package com.leclowndu93150.thaumaturge.network;

import com.leclowndu93150.thaumaturge.port.PortUtil;
import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.content.research.note.HexGrid;
import com.leclowndu93150.thaumaturge.content.research.table.BlockEntityResearchTable;
import com.leclowndu93150.thaumaturge.content.research.table.MenuResearchTable;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import com.leclowndu93150.thaumaturge.port.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.port.ByteBufCodecs;
import com.leclowndu93150.thaumaturge.port.StreamCodec;
import com.leclowndu93150.thaumaturge.port.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import com.leclowndu93150.thaumaturge.port.IPayloadContext;

public record ServerboundTablePlaceAspectPayload(BlockPos pos, int q, int r, Optional<ResourceLocation> aspect)
        implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ServerboundTablePlaceAspectPayload> TYPE =
            new CustomPacketPayload.Type<>(TTIds.rl("table_place_aspect"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ServerboundTablePlaceAspectPayload> STREAM_CODEC =
            StreamCodec.composite(
                    com.leclowndu93150.thaumaturge.port.PortCodecs.BLOCK_POS,
                    ServerboundTablePlaceAspectPayload::pos,
                    ByteBufCodecs.VAR_INT,
                    ServerboundTablePlaceAspectPayload::q,
                    ByteBufCodecs.VAR_INT,
                    ServerboundTablePlaceAspectPayload::r,
                    ByteBufCodecs.optional(com.leclowndu93150.thaumaturge.port.PortCodecs.RESOURCE_LOCATION),
                    ServerboundTablePlaceAspectPayload::aspect,
                    ServerboundTablePlaceAspectPayload::new);

    public static void handle(ServerboundTablePlaceAspectPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            BlockEntityResearchTable table = BlockMenuGuard.target(context, payload.pos(), MenuResearchTable.class);
            if (table == null) {
                return;
            }
            ServerPlayer player = (ServerPlayer) context.player();
            Holder<IAspect> holder = payload.aspect()
                    .flatMap(id -> PortUtil.registries()
                            .lookupOrThrow(IAspect.REGISTRY_KEY)
                            .get(ResourceKey.create(IAspect.REGISTRY_KEY, id)))
                    .map(reference -> (Holder<IAspect>) reference)
                    .orElse(null);
            table.placeAspect(player, new HexGrid.Hex(payload.q(), payload.r()), holder);
        });
    }

    @Override
    public CustomPacketPayload.Type<ServerboundTablePlaceAspectPayload> type() {
        return TYPE;
    }
}
