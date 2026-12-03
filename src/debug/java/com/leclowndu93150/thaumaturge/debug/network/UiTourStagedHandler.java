package com.leclowndu93150.thaumaturge.debug.network;

import com.leclowndu93150.thaumaturge.debug.client.ClientCloseUp;
import com.leclowndu93150.thaumaturge.port.IPayloadContext;

/**
 * Runs the client-only half of the staging ack. Kept in its own class, like the raycast handler, so the payload
 * registration itself never loads a client-only camera on a dedicated server.
 */
public final class UiTourStagedHandler {

    private UiTourStagedHandler() {}

    public static void handle(ClientboundUiTourStagedPayload payload, IPayloadContext context) {
        context.enqueueWork(ClientCloseUp::onStaged);
    }
}
