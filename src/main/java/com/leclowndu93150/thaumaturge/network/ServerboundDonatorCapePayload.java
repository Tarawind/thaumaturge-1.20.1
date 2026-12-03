package com.leclowndu93150.thaumaturge.network;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.content.donator.DonatorPerks;
import com.leclowndu93150.thaumaturge.port.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.port.ByteBufCodecs;
import com.leclowndu93150.thaumaturge.port.StreamCodec;
import com.leclowndu93150.thaumaturge.port.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import com.leclowndu93150.thaumaturge.port.IPayloadContext;

public record ServerboundDonatorCapePayload(boolean visible) implements CustomPacketPayload {
    public static final Type<ServerboundDonatorCapePayload> TYPE = new Type<>(TTIds.rl("donator_cape"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ServerboundDonatorCapePayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.BOOL, ServerboundDonatorCapePayload::visible, ServerboundDonatorCapePayload::new);

    public static void handle(ServerboundDonatorCapePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                DonatorPerks.setCapeVisible(player, payload.visible());
            }
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
