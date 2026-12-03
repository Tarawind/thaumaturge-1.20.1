package com.leclowndu93150.thaumaturge.content.research;

import com.leclowndu93150.thaumaturge.port.attachment.PortAttachments;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.content.research.pool.AspectPools;
import com.leclowndu93150.thaumaturge.network.ClientboundKnowledgeSyncPayload;
import com.leclowndu93150.thaumaturge.port.PacketDistributor;
import net.minecraftforge.event.entity.player.PlayerEvent;
import com.leclowndu93150.thaumaturge.registry.TTAttachments;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import com.leclowndu93150.thaumaturge.port.event.PlayerTickEvent;

@EventBusSubscriber(modid = TTIds.MODID)
public final class ResearchSyncEvents {
    private ResearchSyncEvents() {}

    /** A joining client starts from nothing, so the whole book is sent the moment it is in the world. */
    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            PacketDistributor.sendToPlayer(
                    player,
                    new ClientboundKnowledgeSyncPayload(
                            PortAttachments.get(player, TTAttachments.KNOWLEDGE)));
            AspectPools.seedIfNew(player);
            AspectPools.sendFull(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        PlayerKnowledge knowledge = PortAttachments.get(player, TTAttachments.KNOWLEDGE);
        if (knowledge.takeSyncPending()) {
            PacketDistributor.sendToPlayer(player, new ClientboundKnowledgeSyncPayload(knowledge));
        }
        AspectPools.flush(player);
    }
}
