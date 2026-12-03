package com.leclowndu93150.thaumaturge.port.client;

import com.mojang.blaze3d.vertex.VertexConsumer;

/**
 * 1.21 renamed the {@link VertexConsumer} entry points ({@code vertex} -> {@code addVertex}, {@code color} ->
 * {@code setColor}, {@code overlayCoords} -> {@code setUv1}, ...). Ported render code implements the new names, so this
 * interface declares them and feeds the 1.20.1 names into them; {@link PortVertex} does the reverse for wrapped
 * consumers.
 */
public interface PortVertexConsumer extends VertexConsumer {

    VertexConsumer addVertex(float x, float y, float z);

    VertexConsumer setColor(int red, int green, int blue, int alpha);

    VertexConsumer setUv(float u, float v);

    VertexConsumer setUv1(int u, int v);

    VertexConsumer setUv2(int u, int v);

    VertexConsumer setNormal(float normalX, float normalY, float normalZ);

    @Override
    default VertexConsumer vertex(double x, double y, double z) {
        return addVertex((float) x, (float) y, (float) z);
    }

    @Override
    default VertexConsumer color(int red, int green, int blue, int alpha) {
        return setColor(red, green, blue, alpha);
    }

    @Override
    default VertexConsumer uv(float u, float v) {
        return setUv(u, v);
    }

    @Override
    default VertexConsumer overlayCoords(int u, int v) {
        return setUv1(u, v);
    }

    @Override
    default VertexConsumer uv2(int u, int v) {
        return setUv2(u, v);
    }

    @Override
    default VertexConsumer normal(float x, float y, float z) {
        return setNormal(x, y, z);
    }
}
