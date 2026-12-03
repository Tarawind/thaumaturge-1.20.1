package com.leclowndu93150.thaumaturge.port;

import java.util.function.Function;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.ITeleporter;

/**
 * A teleport destination. 1.21 expresses this as {@code DimensionTransition}, which the portal block returns and
 * {@code Entity#changeDimension} consumes. 1.20.1 has no such type: the level change is Forge's
 * {@link ITeleporter}, and where the entity lands is decided inside it.
 */
public record PortTeleport(ServerLevel level, Vec3 pos, float yRot, float xRot) {

    public void apply(ServerPlayer player) {
        player.changeDimension(level, new ITeleporter() {
            @Override
            public Entity placeEntity(
                    Entity entity,
                    ServerLevel source,
                    ServerLevel destination,
                    float yaw,
                    Function<Boolean, Entity> repositionEntity) {
                Entity moved = repositionEntity.apply(false);
                moved.moveTo(pos.x, pos.y, pos.z, yRot, xRot);
                moved.setDeltaMovement(Vec3.ZERO);
                return moved;
            }
        });
    }
}
