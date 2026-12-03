package com.leclowndu93150.thaumaturge.debug.network;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.port.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.port.StreamCodec;
import com.leclowndu93150.thaumaturge.port.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Sent once after {@code UiTourLayout.stage} has returned: the park is built and the player has been moved onto it.
 *
 * <p>Staging rebuilds twenty stations and both exhibit walls on the server thread, which took 26 seconds on a cold world.
 * A camera that starts its station cycle on the request alone therefore photographs whatever the player was looking at
 * when they joined - the first wisp close-up caught a beach at the world spawn - so it waits for this ack instead.
 */
public record ClientboundUiTourStagedPayload() implements CustomPacketPayload {
    public static final ClientboundUiTourStagedPayload INSTANCE = new ClientboundUiTourStagedPayload();

    public static final Type<ClientboundUiTourStagedPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(TTIds.MODID, "debug/ui_tour_staged"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundUiTourStagedPayload> STREAM_CODEC =
            StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
