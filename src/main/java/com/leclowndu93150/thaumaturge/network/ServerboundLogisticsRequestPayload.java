package com.leclowndu93150.thaumaturge.network;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.content.golem.logistics.MenuGolemLogistics;
import com.leclowndu93150.thaumaturge.port.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.port.ByteBufCodecs;
import com.leclowndu93150.thaumaturge.port.StreamCodec;
import com.leclowndu93150.thaumaturge.port.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import com.leclowndu93150.thaumaturge.port.IPayloadContext;

public record ServerboundLogisticsRequestPayload(ItemStack stack, int amount) implements CustomPacketPayload {
    public static final Type<ServerboundLogisticsRequestPayload> TYPE = new Type<>(TTIds.rl("logistics_request"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ServerboundLogisticsRequestPayload> STREAM_CODEC =
            StreamCodec.composite(
                    com.leclowndu93150.thaumaturge.port.PortCodecs.ITEM_STACK,
                    ServerboundLogisticsRequestPayload::stack,
                    ByteBufCodecs.VAR_INT,
                    ServerboundLogisticsRequestPayload::amount,
                    ServerboundLogisticsRequestPayload::new);

    public static void handle(ServerboundLogisticsRequestPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player
                    && player.containerMenu instanceof MenuGolemLogistics menu) {
                menu.request(payload.stack(), payload.amount());
            }
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
