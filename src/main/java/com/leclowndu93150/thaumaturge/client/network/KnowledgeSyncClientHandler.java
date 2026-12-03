package com.leclowndu93150.thaumaturge.client.network;

import com.leclowndu93150.thaumaturge.content.research.PlayerKnowledge;
import com.leclowndu93150.thaumaturge.network.ClientboundKnowledgeSyncPayload;
import com.leclowndu93150.thaumaturge.port.IPayloadContext;
import com.leclowndu93150.thaumaturge.port.attachment.PortAttachments;
import com.leclowndu93150.thaumaturge.registry.TTAttachments;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/** Applies the server's knowledge snapshot to the client's own copy, which is what the book draws from. */
public final class KnowledgeSyncClientHandler {
    private KnowledgeSyncClientHandler() {}

    public static void handle(ClientboundKnowledgeSyncPayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            LocalPlayer player = Minecraft.getInstance().player;
            if (player == null) {
                return;
            }
            ((PlayerKnowledge) PortAttachments.get(player, TTAttachments.KNOWLEDGE)).copyFrom(payload.knowledge());
        });
    }
}
