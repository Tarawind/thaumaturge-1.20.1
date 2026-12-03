package com.leclowndu93150.thaumaturge.port;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;

public final class PacketDistributor {

    private PacketDistributor() {
    }

    public static void sendToServer(CustomPacketPayload payload) {
        NetworkCore.sendToServer(payload);
    }

    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        NetworkCore.sendToPlayer(player, payload);
    }

    public static void sendToAllPlayers(CustomPacketPayload payload) {
        NetworkCore.sendToAllPlayers(payload);
    }

    public static void sendToPlayersNear(
            ServerLevel level, ServerPlayer excluded, double x, double y, double z, double radius,
            CustomPacketPayload payload) {
        NetworkCore.sendToPlayersNear(level, excluded, x, y, z, radius, payload);
    }

    public static void sendToPlayersTrackingChunk(ServerLevel level, ChunkPos pos, CustomPacketPayload payload) {
        NetworkCore.sendToTrackingChunk(level, pos, payload);
    }

    public static void sendToPlayersTrackingEntity(Entity entity, CustomPacketPayload payload) {
        NetworkCore.sendToTrackingEntity(entity, payload);
    }

    public static void sendToPlayersTrackingEntityAndSelf(Entity entity, CustomPacketPayload payload) {
        NetworkCore.sendToTrackingEntityAndSelf(entity, payload);
    }
}
