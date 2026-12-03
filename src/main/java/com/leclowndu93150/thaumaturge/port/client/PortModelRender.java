package com.leclowndu93150.thaumaturge.port.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import com.leclowndu93150.thaumaturge.port.PortColors;

/**
 * 1.21 takes the tint of a model render as one ARGB int; 1.20.1 wants four floats.
 */
public final class PortModelRender {

    private PortModelRender() {}

    public static void renderToBuffer(
            Model model,
            PoseStack pose,
            VertexConsumer buffer,
            int packedLight,
            int packedOverlay,
            int color) {
        model.renderToBuffer(
                pose,
                buffer,
                packedLight,
                packedOverlay,
                PortColors.red(color) / 255.0F,
                PortColors.green(color) / 255.0F,
                PortColors.blue(color) / 255.0F,
                PortColors.alpha(color) / 255.0F);
    }

    public static void renderPart(
            ModelPart part, PoseStack pose, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        part.render(
                pose,
                buffer,
                packedLight,
                packedOverlay,
                PortColors.red(color) / 255.0F,
                PortColors.green(color) / 255.0F,
                PortColors.blue(color) / 255.0F,
                PortColors.alpha(color) / 255.0F);
    }
}
