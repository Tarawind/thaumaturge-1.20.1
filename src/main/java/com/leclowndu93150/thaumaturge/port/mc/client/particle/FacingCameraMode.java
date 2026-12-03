package com.leclowndu93150.thaumaturge.port.mc.client.particle;

import net.minecraft.client.Camera;
import org.joml.Quaternionf;

/**
 * 1.21 lets a particle nominate how its quad is oriented; 1.20.1 only ever billboards against the camera. Particles
 * that must stay off-axis supply their own rotation, the rest take {@link #LOOKAT_XYZ}.
 */
public interface FacingCameraMode {
    void setRotation(Quaternionf target, Camera camera, float partialTick);

    FacingCameraMode LOOKAT_XYZ = (target, camera, partialTick) -> target.set(camera.rotation());
}
