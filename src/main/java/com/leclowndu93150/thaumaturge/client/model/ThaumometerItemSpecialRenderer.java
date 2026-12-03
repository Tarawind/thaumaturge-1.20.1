package com.leclowndu93150.thaumaturge.client.model;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.client.golem.GolemMeshes;
import com.leclowndu93150.thaumaturge.client.model.mesh.TTMesh;
import com.leclowndu93150.thaumaturge.client.model.mesh.TTMeshPart;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Draws the thaumometer from its mesh with explicit no-cull render types. The shared mesh model baked with cutout
 * culling dropped every quad (the scanner quad winding is inward), which left the item empty in the GUI and the
 * hand; the wand had the same failure and is fixed the same way.
 */
public final class ThaumometerItemSpecialRenderer extends BlockEntityWithoutLevelRenderer {
    private static final ResourceLocation MESH = TTIds.rl("models/mesh/scanner.ttmesh");
    private static final ResourceLocation BODY_TEXTURE = TTIds.rl("textures/item/scanner.png");
    private static final ResourceLocation PANE_TEXTURE = TTIds.rl("textures/item/scanscreen.png");
    private static final RenderType BODY = RenderType.entityCutoutNoCull(BODY_TEXTURE);
    private static final RenderType PANE = RenderType.entityTranslucent(PANE_TEXTURE);
    private static final String PANE_SLOT = "pane";
    private static final float CENTER = 0.5F;
    private static final int WHITE = 0xFFFFFFFF;

    public ThaumometerItemSpecialRenderer() {
        super(
                Minecraft.getInstance().getBlockEntityRenderDispatcher(),
                Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(
            ItemStack stack,
            ItemDisplayContext displayContext,
            PoseStack poseStack,
            MultiBufferSource buffers,
            int light,
            int overlay) {
        poseStack.pushPose();
        // Match the baked mesh path, which centres the exported scanner mesh on +0.5 before the display transform.
        poseStack.translate(CENTER, CENTER, CENTER);
        TTMesh mesh = GolemMeshes.get(MESH);
        for (TTMeshPart part : mesh.parts()) {
            RenderType type = PANE_SLOT.equals(part.materialSlot()) ? PANE : BODY;
            GolemMeshes.renderPart(part, poseStack.last(), buffers.getBuffer(type), light, WHITE);
        }
        poseStack.popPose();
    }
}
