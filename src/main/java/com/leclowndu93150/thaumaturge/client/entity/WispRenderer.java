package com.leclowndu93150.thaumaturge.client.entity;
import com.leclowndu93150.thaumaturge.port.client.PortRender;
import com.leclowndu93150.thaumaturge.port.PortColors;

import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.client.effect.LateWorldRenderQueue;
import com.leclowndu93150.thaumaturge.client.render.NodeTexture;
import com.leclowndu93150.thaumaturge.client.render.TTRenderTypes;
import com.leclowndu93150.thaumaturge.content.entity.WispEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public final class WispRenderer extends EntityRenderer<WispEntity> {
    private static final ResourceLocation NODES = NodeTexture.GLOW;

    private static final RenderType NODES_TYPE = TTRenderTypes.fxAdditiveAlphaTest(NODES);

    // The animation starts on the strip NodeTexture premultiplies, so the sampled frames are the glow-corrected ones.
    private static final int NODE_FRAME_START = NodeTexture.WISP_STRIP * NodeTexture.GRID;
    private static final int FRAME_SPREAD = 16;
    private static final float CORE_SCALE = 0.4F;
    private static final float AURA_SCALE = 0.7F;
    private static final float CORE_ALPHA = 0.9F;
    private static final float AURA_ALPHA = 0.4F;
    private static final float QUAD_HALF_FACTOR = 0.5F;
    private static final float CENTER_Y = 0.45F;
    private static final int LEGACY_LIGHT = LightTexture.pack(14, 0);

    public WispRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public void render(
            WispEntity entity,
            float entityYaw,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource buffers,
            int light) {
        if (entity.isDeadOrDying()) {
            return;
        }
        Holder<IAspect> aspect = entity.aspect();
        int color = aspect == null ? 0xFFFFFF : aspect.value().color();
        int frame = entity.tickCount % FRAME_SPREAD;
        Vec3 origin = entity.getPosition(partialTick).add(0.0, CENTER_Y, 0.0);
        LateWorldRenderQueue.enqueue(origin, (latePose, lateBuffers) -> {
            latePose.mulPose(
                    Minecraft.getInstance().gameRenderer.getMainCamera().rotation());
            int nodeFrame = NODE_FRAME_START + frame;
            drawQuad(lateBuffers, latePose, glowRenderType(), NodeTexture.GRID, nodeFrame, AURA_SCALE, color, AURA_ALPHA);
            drawQuad(lateBuffers, latePose, glowRenderType(), NodeTexture.GRID, nodeFrame, CORE_SCALE, 0xFFFFFF, CORE_ALPHA);
        });
    }

    @Override
    public ResourceLocation getTextureLocation(WispEntity entity) {
        return glowAtlas();
    }

    /** The generated premultiplied atlas every wisp quad samples; wisps must never draw the straight-alpha one. */
    static ResourceLocation glowAtlas() {
        return NODES;
    }

    /** The additive-alpha-test layer those premultiplied pixels are blended with. */
    static RenderType glowRenderType() {
        return NODES_TYPE;
    }

    private static void drawQuad(
            MultiBufferSource buffers,
            PoseStack poseStack,
            RenderType type,
            int grid,
            int frame,
            float scale,
            int color,
            float alpha) {
        float texFrame = 1.0F / grid;
        float u0 = (frame % grid) * texFrame;
        float v0 = (frame / grid) * texFrame;
        float u1 = u0 + texFrame;
        float v1 = v0 + texFrame;
        float half = scale * QUAD_HALF_FACTOR;
        int tint = PortColors.colorFromFloat(
                alpha, PortColors.red(color) / 255.0F, PortColors.green(color) / 255.0F, PortColors.blue(color) / 255.0F);
        VertexConsumer buffer = buffers.getBuffer(type);
        Matrix4f mat = poseStack.last().pose();
        PortRender.addVertex(buffer, mat, -half, -half, 0.0F).setUv(u1, v1).setColor(tint).setLight(LEGACY_LIGHT).endVertex();
        PortRender.addVertex(buffer, mat, -half, half, 0.0F).setUv(u1, v0).setColor(tint).setLight(LEGACY_LIGHT).endVertex();
        PortRender.addVertex(buffer, mat, half, half, 0.0F).setUv(u0, v0).setColor(tint).setLight(LEGACY_LIGHT).endVertex();
        PortRender.addVertex(buffer, mat, half, -half, 0.0F).setUv(u0, v1).setColor(tint).setLight(LEGACY_LIGHT).endVertex();
    }
}
