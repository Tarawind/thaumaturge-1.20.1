package com.leclowndu93150.thaumaturge.content.eldritch.portal;

import com.leclowndu93150.thaumaturge.port.PortTeleport;
import com.leclowndu93150.thaumaturge.config.ThaumaturgeServerConfig;
import com.leclowndu93150.thaumaturge.content.world.space.LevelSpaces;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

final class ReturnPointFinder {
    private static final int RING_RADIUS = 4;
    private static final int RING_HEIGHT = 3;

    private ReturnPointFinder() {}

    static PortTeleport find(ServerPlayer player, ServerLevel level, BlockPos anchor, BlockPos worldAnchor) {
        var frame = LevelSpaces.frameOf(level, anchor);
        Optional<Vec3> landing = Optional.empty();
        if (!frame.isWorld()) {
            landing = SafeSpot.near(
                            level,
                            anchor,
                            RING_RADIUS,
                            RING_HEIGHT,
                            pos -> frame.equals(LevelSpaces.frameOf(level, pos))
                                    && LevelSpaces.loadedChunk(level, pos) != null)
                    .map(pos -> frame.toWorld(Vec3.atBottomCenterOf(pos)));
        }
        if (landing.isEmpty() && !LevelSpaces.isPlot(level, worldAnchor)) {
            level.getChunkAt(worldAnchor);
            landing = SafeSpot.near(level, worldAnchor, RING_RADIUS, RING_HEIGHT)
                    .or(() -> surface(level, worldAnchor, ThaumaturgeServerConfig.LABYRINTH.returnSearchRadius.get()))
                    .map(Vec3::atBottomCenterOf);
        }
        if (landing.isPresent()) {
            return new PortTeleport(level, landing.get(), player.getYRot(), player.getXRot());
        }
        return respawn(player);
    }

    /** The 1.21 call returned a transition built from the respawn block; 1.20.1 resolves the spot directly. */
    private static PortTeleport respawn(ServerPlayer player) {
        ServerLevel level = player.server.getLevel(player.getRespawnDimension());
        BlockPos respawn = player.getRespawnPosition();
        if (level == null || respawn == null) {
            return new PortTeleport(
                    player.serverLevel(), Vec3.atBottomCenterOf(player.serverLevel().getSharedSpawnPos()), player.getYRot(), player.getXRot());
        }
        Optional<Vec3> spot = Player.findRespawnPositionAndUseSpawnBlock(
                level, respawn, player.getRespawnAngle(), player.isRespawnForced(), false);
        return new PortTeleport(
                level, spot.orElseGet(() -> Vec3.atBottomCenterOf(level.getSharedSpawnPos())), player.getRespawnAngle(), 0.0F);
    }

    private static Optional<BlockPos> surface(ServerLevel level, BlockPos center, int maxRadius) {
        for (int radius = 0; radius <= maxRadius; radius++) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != radius) {
                        continue;
                    }
                    Optional<BlockPos> spot = SafeSpot.surface(level, center.getX() + dx, center.getZ() + dz);
                    if (spot.isPresent()) {
                        return spot;
                    }
                }
            }
        }
        return Optional.empty();
    }
}
