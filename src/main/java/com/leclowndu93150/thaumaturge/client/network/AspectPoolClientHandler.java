package com.leclowndu93150.thaumaturge.client.network;

import com.leclowndu93150.thaumaturge.content.research.pool.AspectPoolData;
import com.leclowndu93150.thaumaturge.network.ClientboundAspectPoolSyncPayload;
import com.leclowndu93150.thaumaturge.port.IPayloadContext;
import com.leclowndu93150.thaumaturge.port.attachment.PortAttachments;
import com.leclowndu93150.thaumaturge.registry.TTAttachments;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/** Applies the server's aspect pool, which is what makes an aspect's symbol visible on items and in the research table. */
public final class AspectPoolClientHandler {
    private AspectPoolClientHandler() {}

    public static void handle(ClientboundAspectPoolSyncPayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            LocalPlayer player = Minecraft.getInstance().player;
            if (player == null) {
                return;
            }
            ((AspectPoolData) PortAttachments.get(player, TTAttachments.ASPECT_POOL)).copyFrom(payload.pool());
        });
    }
}
