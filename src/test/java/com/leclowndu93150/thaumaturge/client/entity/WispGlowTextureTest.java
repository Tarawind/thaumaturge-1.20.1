package com.leclowndu93150.thaumaturge.client.entity;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.leclowndu93150.thaumaturge.client.render.NodeTexture;
import com.leclowndu93150.thaumaturge.client.render.TTRenderTypes;
import org.junit.jupiter.api.Test;

/** Regression guard: wisps sample the generated premultiplied copy, never the straight-alpha node atlas. */
class WispGlowTextureTest {
    @Test
    void wispsDrawTheGeneratedGlowCopyWithTheAdditiveAlphaTestLayer() {
        assertSame(NodeTexture.GLOW, WispRenderer.glowAtlas());
        assertNotEquals(
                NodeTexture.TEXTURE,
                WispRenderer.glowAtlas(),
                "the straight-alpha atlas would add the bright RGB of transparent texels around a wisp");
        // Premultiplied pixels are only correct under additive blending.
        assertSame(TTRenderTypes.fxAdditiveAlphaTest(NodeTexture.GLOW), WispRenderer.glowRenderType());
    }
}
