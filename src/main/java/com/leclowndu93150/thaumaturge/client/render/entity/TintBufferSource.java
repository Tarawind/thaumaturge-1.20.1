package com.leclowndu93150.thaumaturge.client.render.entity;
import com.leclowndu93150.thaumaturge.port.PortColors;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.FastColor.ARGB32;
import net.minecraftforge.client.model.pipeline.VertexConsumerWrapper;
import org.jetbrains.annotations.NotNull;

public final class TintBufferSource implements MultiBufferSource {
    private final MultiBufferSource parent;
    private final int tint;

    public TintBufferSource(MultiBufferSource parent, int tint) {
        this.parent = parent;
        this.tint = tint;
    }

    @Override
    public @NotNull VertexConsumer getBuffer(RenderType renderType) {
        return new TintWrapper(parent.getBuffer(renderType), tint);
    }

    private static final class TintWrapper extends VertexConsumerWrapper {
        private final int tintRed;
        private final int tintGreen;
        private final int tintBlue;
        private final int tintAlpha;

        TintWrapper(VertexConsumer parent, int tint) {
            super(parent);
            this.tintRed = PortColors.red(tint);
            this.tintGreen = PortColors.green(tint);
            this.tintBlue = PortColors.blue(tint);
            this.tintAlpha = PortColors.alpha(tint);
        }

        @Override
        public VertexConsumer color(int red, int green, int blue, int alpha) {
            return super.color(
                    red * tintRed / 255, green * tintGreen / 255, blue * tintBlue / 255, alpha * tintAlpha / 255);
        }
    }
}
