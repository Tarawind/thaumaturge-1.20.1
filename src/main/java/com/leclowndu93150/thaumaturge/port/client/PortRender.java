package com.leclowndu93150.thaumaturge.port.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class PortRender {

    private PortRender() {
    }

    public static PortVertex addVertex(VertexConsumer consumer, Matrix4f pose, float x, float y, float z) {
        Vector3f position = pose.transformPosition(new Vector3f(x, y, z));
        consumer.vertex(position.x(), position.y(), position.z());
        return new PortVertex(consumer);
    }

    /** 1.21 vertex entry point on 1.20.1's vertex consumer. */
    public static PortVertex addVertex(VertexConsumer consumer, PoseStack.Pose pose, float x, float y, float z) {
        Vector3f position = pose.pose().transformPosition(new Vector3f(x, y, z));
        consumer.vertex(position.x(), position.y(), position.z());
        return new PortVertex(consumer);
    }

    public static PortVertex addVertex(VertexConsumer consumer, float x, float y, float z) {
        return addVertex(consumer, IDENTITY, x, y, z);
    }

    private static final Matrix4f IDENTITY = new Matrix4f();
}
