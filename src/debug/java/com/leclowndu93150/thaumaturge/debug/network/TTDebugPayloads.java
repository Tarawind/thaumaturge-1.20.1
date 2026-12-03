package com.leclowndu93150.thaumaturge.debug.network;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.port.NetworkCore;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.network.NetworkDirection;

/**
 * 1.20.1 has no payload-registration event; the port's {@link NetworkCore} registers each payload on the Forge
 * {@code SimpleChannel} instead, so the handlers are pinned during common setup.
 */
@EventBusSubscriber(modid = TTIds.MODID, bus = EventBusSubscriber.Bus.MOD)
public final class TTDebugPayloads {

    private TTDebugPayloads() {}

    @SubscribeEvent
    public static void register(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            NetworkCore.register(
                    NetworkDirection.PLAY_TO_CLIENT,
                    ClientboundToggleRaycastDebugPayload.TYPE,
                    ClientboundToggleRaycastDebugPayload.STREAM_CODEC,
                    (payload, context) -> ToggleRaycastDebugHandler.handle(payload, context));
            NetworkCore.register(
                    NetworkDirection.PLAY_TO_CLIENT,
                    ClientboundUiTourStagedPayload.TYPE,
                    ClientboundUiTourStagedPayload.STREAM_CODEC,
                    (payload, context) -> UiTourStagedHandler.handle(payload, context));
            NetworkCore.register(
                    NetworkDirection.PLAY_TO_SERVER,
                    ServerboundUiTourPayload.TYPE,
                    ServerboundUiTourPayload.STREAM_CODEC,
                    ServerboundUiTourPayload::handle);
            NetworkCore.register(
                    NetworkDirection.PLAY_TO_SERVER,
                    ServerboundPayloadProbePayload.TYPE,
                    ServerboundPayloadProbePayload.STREAM_CODEC,
                    ServerboundPayloadProbePayload::handle);
            NetworkCore.register(
                    NetworkDirection.PLAY_TO_CLIENT,
                    ClientboundRaycastDebugPayload.TYPE,
                    ClientboundRaycastDebugPayload.STREAM_CODEC,
                    (payload, context) -> ToggleRaycastDebugHandler.handleServerRaycast(payload, context));
        });
    }
}
