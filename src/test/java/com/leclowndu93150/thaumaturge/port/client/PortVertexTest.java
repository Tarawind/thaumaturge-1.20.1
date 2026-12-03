package com.leclowndu93150.thaumaturge.port.client;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import org.joml.Matrix4f;
import org.junit.jupiter.api.Test;

/**
 * The ported renderers use 1.21's order-independent vertex API, but 1.20.1 BufferBuilder only accepts an attribute
 * when it is the format's next element. These cases reproduce the chains that crashed the portal renderer
 * (UV before colour on NEW_ENTITY) and check the other formats the port draws with.
 */
class PortVertexTest {
    private static final Matrix4f IDENTITY = new Matrix4f();

    @Test
    void newEntityAcceptsUvBeforeColor() {
        BufferBuilder buffer = begin(DefaultVertexFormat.NEW_ENTITY);
        for (int i = 0; i < 4; i++) {
            PortRender.addVertex(buffer, IDENTITY, i, i, 0.0F)
                    .setUv(0.0F, 0.0F)
                    .setColor(0x80FFFFFF)
                    .setOverlay(0x000A0000)
                    .setLight(0x00F000F0)
                    .setNormal(0.0F, 0.0F, 1.0F)
                    .endVertex();
        }
        assertVertexCount(buffer, 4);
    }

    @Test
    void particleAcceptsColorBeforeUv() {
        BufferBuilder buffer = begin(DefaultVertexFormat.PARTICLE);
        for (int i = 0; i < 4; i++) {
            PortRender.addVertex(buffer, IDENTITY, i, i, 0.0F)
                    .setColor(0xFFFFFFFF)
                    .setLight(0x00F000F0)
                    .setUv(0.0F, 0.0F)
                    .endVertex();
        }
        assertVertexCount(buffer, 4);
    }

    @Test
    void positionColorFillsOnlyTheElementsItHas() {
        BufferBuilder buffer = begin(DefaultVertexFormat.POSITION_COLOR);
        for (int i = 0; i < 4; i++) {
            PortRender.addVertex(buffer, IDENTITY, i, i, 0.0F)
                    .setColor(0xFF00FF00)
                    .endVertex();
        }
        assertVertexCount(buffer, 4);
    }

    @Test
    void blockDefaultsTheElementsTheCallerOmits() {
        BufferBuilder buffer = begin(DefaultVertexFormat.BLOCK);
        for (int i = 0; i < 4; i++) {
            PortRender.addVertex(buffer, IDENTITY, i, i, 0.0F)
                    .setColor(0xFFFFFFFF)
                    .setUv(0.0F, 0.0F)
                    .setOverlay(0x000A0000)
                    .setLight(0x00F000F0)
                    .endVertex();
        }
        assertVertexCount(buffer, 4);
    }

    @Test
    void wrapperDelegateUsesTheDeferredFallback() {
        BufferBuilder buffer = begin(DefaultVertexFormat.NEW_ENTITY);
        VertexConsumer wrapper = new ForwardingConsumer(buffer);
        for (int i = 0; i < 4; i++) {
            PortRender.addVertex(wrapper, IDENTITY, i, i, 0.0F)
                    .setUv(0.0F, 0.0F)
                    .setColor(0x80FFFFFF)
                    .setOverlay(0x000A0000)
                    .setLight(0x00F000F0)
                    .setNormal(0.0F, 0.0F, 1.0F)
                    .endVertex();
        }
        assertVertexCount(buffer, 4);
    }

    @Test
    void newEntityWithNoOptionalAttributesStillCompletes() {
        BufferBuilder buffer = begin(DefaultVertexFormat.NEW_ENTITY);
        for (int i = 0; i < 4; i++) {
            PortRender.addVertex(buffer, IDENTITY, i, i, 0.0F).endVertex();
        }
        assertVertexCount(buffer, 4);
    }

    /** A plain decorator that is deliberately not a BufferVertexConsumer, like the occluding-effect wrapper. */
    private static final class ForwardingConsumer implements VertexConsumer {
        private final BufferBuilder delegate;

        private ForwardingConsumer(BufferBuilder delegate) {
            this.delegate = delegate;
        }

        @Override
        public VertexConsumer vertex(double x, double y, double z) {
            delegate.vertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer color(int red, int green, int blue, int alpha) {
            delegate.color(red, green, blue, alpha);
            return this;
        }

        @Override
        public VertexConsumer uv(float u, float v) {
            delegate.uv(u, v);
            return this;
        }

        @Override
        public VertexConsumer overlayCoords(int u, int v) {
            delegate.overlayCoords(u, v);
            return this;
        }

        @Override
        public VertexConsumer uv2(int u, int v) {
            delegate.uv2(u, v);
            return this;
        }

        @Override
        public VertexConsumer normal(float x, float y, float z) {
            delegate.normal(x, y, z);
            return this;
        }

        @Override
        public void endVertex() {
            delegate.endVertex();
        }

        @Override
        public void defaultColor(int red, int green, int blue, int alpha) {
            delegate.defaultColor(red, green, blue, alpha);
        }

        @Override
        public void unsetDefaultColor() {
            delegate.unsetDefaultColor();
        }
    }

    private static BufferBuilder begin(VertexFormat format) {
        BufferBuilder buffer = new BufferBuilder(1536);
        buffer.begin(VertexFormat.Mode.QUADS, format);
        return buffer;
    }

    private static void assertVertexCount(BufferBuilder buffer, int expected) {
        var rendered = assertDoesNotThrow(buffer::end, "end() should not throw for a completed vertex");
        try {
            assertEquals(expected, rendered.drawState().vertexCount());
        } finally {
            rendered.release();
        }
    }
}
