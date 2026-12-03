package com.leclowndu93150.thaumaturge.port.client;

import com.mojang.blaze3d.vertex.BufferVertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import org.joml.Matrix3f;
import org.joml.Vector3f;

/**
 * 1.20.1 vertex consumer with the 1.21 method names the ported render code uses.
 *
 * <p>1.20.1's {@link BufferVertexConsumer} setters are format-order sensitive: each setter only writes when the
 * delegate's current element has the matching usage (and UV index), so the 1.21-style chains that supply UV before
 * colour on {@code NEW_ENTITY} silently skip the colour, never reach the normal, and make
 * {@code BufferBuilder.endVertex()} throw "Not filled all elements of the vertex". The ported code is written
 * against 1.21's order-independent API, so this wrapper records the attributes and writes them in the delegate's
 * actual order at {@code endVertex()}.
 *
 * <p>The position is supplied before this wrapper is created ({@link PortRender#addVertex}), which leaves the
 * delegate on the first non-position element. Unset attributes get neutral defaults rather than being skipped.
 */
public class PortVertex implements VertexConsumer {

    private static final int DEFAULT_COLOR = 0xFFFFFFFF;
    private static final int DEFAULT_LIGHT = 0x00F000F0;
    private static final int DEFAULT_OVERLAY = OverlayTexture.NO_OVERLAY;

    private final VertexConsumer delegate;

    private boolean colorSet;
    private int color = DEFAULT_COLOR;
    private boolean uvSet;
    private float u;
    private float v;
    private boolean overlaySet;
    private int overlayU;
    private int overlayV;
    private boolean lightSet;
    private int lightU;
    private int lightV;
    private boolean normalSet;
    private float normalX;
    private float normalY = 1.0F;
    private float normalZ;

    public PortVertex(VertexConsumer delegate) {
        this.delegate = delegate;
    }

    public VertexConsumer delegate() {
        return delegate;
    }

    @Override
    public VertexConsumer vertex(double x, double y, double z) {
        // The position must be written straight away: BufferBuilder advances to the next element here, and the
        // wrapper relies on that starting point.
        delegate.vertex(x, y, z);
        return this;
    }

    @Override
    public VertexConsumer color(int red, int green, int blue, int alpha) {
        this.color = pack(red, green, blue, alpha);
        this.colorSet = true;
        return this;
    }

    @Override
    public VertexConsumer uv(float u, float v) {
        this.u = u;
        this.v = v;
        this.uvSet = true;
        return this;
    }

    @Override
    public VertexConsumer overlayCoords(int u, int v) {
        this.overlayU = u;
        this.overlayV = v;
        this.overlaySet = true;
        return this;
    }

    @Override
    public VertexConsumer uv2(int u, int v) {
        this.lightU = u;
        this.lightV = v;
        this.lightSet = true;
        return this;
    }

    @Override
    public VertexConsumer normal(float x, float y, float z) {
        this.normalX = x;
        this.normalY = y;
        this.normalZ = z;
        this.normalSet = true;
        return this;
    }

    @Override
    public void endVertex() {
        if (delegate instanceof BufferVertexConsumer buffer) {
            flushInFormatOrder(buffer);
        } else {
            flushFallback();
        }
        delegate.endVertex();
    }

    /**
     * Writes every remaining element of the delegate's format. BufferVertexConsumer's setters write and advance
     * only when the current element matches, so choosing the setter from the current element both fills it and
     * moves the delegate on until it wraps back to {@code POSITION} for {@code endVertex()}.
     */
    private void flushInFormatOrder(BufferVertexConsumer buffer) {
        for (int guard = 0; guard < 32; guard++) {
            VertexFormatElement element = buffer.currentElement();
            switch (element.getUsage()) {
                case POSITION -> {
                    // Position was written by PortRender.addVertex. If it is still current, the caller never
                    // supplied one; let the delegate report that rather than corrupting the first element.
                    return;
                }
                case COLOR -> buffer.color(colorSet ? color : DEFAULT_COLOR);
                case UV -> flushUv(buffer, element.getIndex());
                case NORMAL -> buffer.normal(
                        normalSet ? normalX : 0.0F, normalSet ? normalY : 1.0F, normalSet ? normalZ : 0.0F);
                case PADDING -> buffer.nextElement();
                default -> buffer.nextElement();
            }
        }
        throw new IllegalStateException("PortVertex could not finish a vertex; the delegate format never returned to its position element");
    }

    private void flushUv(BufferVertexConsumer buffer, int index) {
        switch (index) {
            case 0 -> buffer.uv(uvSet ? u : 0.0F, uvSet ? v : 0.0F);
            case 1 -> {
                int overlay = overlaySet ? packOverlay(overlayU, overlayV) : DEFAULT_OVERLAY;
                buffer.overlayCoords(overlay & 0xFFFF, overlay >>> 16 & 0xFFFF);
            }
            case 2 -> {
                int light = lightSet ? packLight(lightU, lightV) : DEFAULT_LIGHT;
                buffer.uv2(light & 0xFFFF, light >>> 16 & 0xFFFF);
            }
            default -> buffer.uv(0.0F, 0.0F);
        }
    }

    /**
     * Best effort for consumers that do not expose their vertex format (for example a decorator around the real
     * builder). The port's render paths hand {@code PortVertex} a BufferBuilder, so this only exists so a wrapping
     * consumer still receives the attributes instead of silently losing them.
     */
    private void flushFallback() {
        if (colorSet) {
            delegate.color(color);
        }
        if (uvSet) {
            delegate.uv(u, v);
        }
        if (overlaySet) {
            delegate.overlayCoords(overlayU, overlayV);
        }
        if (lightSet) {
            delegate.uv2(lightU, lightV);
        }
        if (normalSet) {
            delegate.normal(normalX, normalY, normalZ);
        }
    }

    @Override
    public void defaultColor(int red, int green, int blue, int alpha) {
        delegate.defaultColor(red, green, blue, alpha);
    }

    @Override
    public void unsetDefaultColor() {
        delegate.unsetDefaultColor();
    }

    public PortVertex setUv(float u, float v) {
        uv(u, v);
        return this;
    }

    public PortVertex setUv1(int u, int v) {
        overlayCoords(u, v);
        return this;
    }

    public PortVertex setUv2(int u, int v) {
        uv2(u, v);
        return this;
    }

    public PortVertex setColor(int packedArgb) {
        this.color = packedArgb;
        this.colorSet = true;
        return this;
    }

    public PortVertex setColor(float red, float green, float blue, float alpha) {
        return setColor(channel(red), channel(green), channel(blue), channel(alpha));
    }

    public PortVertex setColor(int red, int green, int blue, int alpha) {
        color(red, green, blue, alpha);
        return this;
    }

    public PortVertex setNormal(float x, float y, float z) {
        normal(x, y, z);
        return this;
    }

    public PortVertex setNormal(PoseStack.Pose pose, float x, float y, float z) {
        Vector3f transformed = pose.normal().transform(new Vector3f(x, y, z));
        return setNormal(transformed.x(), transformed.y(), transformed.z());
    }

    public PortVertex setNormal(Matrix3f matrix, float x, float y, float z) {
        Vector3f transformed = matrix.transform(new Vector3f(x, y, z));
        return setNormal(transformed.x(), transformed.y(), transformed.z());
    }

    public PortVertex setLight(int packedLight) {
        lightU = packedLight & 0xFFFF;
        lightV = packedLight >>> 16 & 0xFFFF;
        lightSet = true;
        return this;
    }

    public PortVertex setOverlay(int packedOverlay) {
        overlayU = packedOverlay & 0xFFFF;
        overlayV = packedOverlay >>> 16 & 0xFFFF;
        overlaySet = true;
        return this;
    }

    private static int channel(float value) {
        return Mth.clamp((int) (value * 255.0F + 0.5F), 0, 255);
    }

    private static int pack(int red, int green, int blue, int alpha) {
        return (alpha & 0xFF) << 24 | (red & 0xFF) << 16 | (green & 0xFF) << 8 | (blue & 0xFF);
    }

    private static int packOverlay(int u, int v) {
        return u & 0xFFFF | (v & 0xFFFF) << 16;
    }

    private static int packLight(int u, int v) {
        return u & 0xFFFF | (v & 0xFFFF) << 16;
    }
}
