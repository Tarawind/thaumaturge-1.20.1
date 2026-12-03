package com.leclowndu93150.thaumaturge.port.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderStateShard;

/** Public stand-ins for the RenderStateShard constants 1.20.1 hides behind package access. */
public final class PortRenderStates {
    public static final RenderStateShard.DepthTestStateShard LEQUAL_DEPTH_TEST =
            new RenderStateShard.DepthTestStateShard("lequal_depth_test", 515);
    public static final RenderStateShard.DepthTestStateShard NO_DEPTH_TEST =
            new RenderStateShard.DepthTestStateShard("no_depth_test", 519);

    public static final RenderStateShard.WriteMaskStateShard COLOR_WRITE =
            new RenderStateShard.WriteMaskStateShard(true, false);
    public static final RenderStateShard.WriteMaskStateShard COLOR_DEPTH_WRITE =
            new RenderStateShard.WriteMaskStateShard(true, true);

    public static final RenderStateShard.CullStateShard NO_CULL = new RenderStateShard.CullStateShard(false);

    public static final RenderStateShard.LightmapStateShard LIGHTMAP = new RenderStateShard.LightmapStateShard(true);

    public static final RenderStateShard.ShaderStateShard RENDERTYPE_LIGHTNING_SHADER =
            new RenderStateShard.ShaderStateShard(GameRenderer::getRendertypeLightningShader);
    public static final RenderStateShard.ShaderStateShard RENDERTYPE_ENTITY_TRANSLUCENT_EMISSIVE_SHADER =
            new RenderStateShard.ShaderStateShard(GameRenderer::getRendertypeEntityTranslucentEmissiveShader);

    public static final RenderStateShard.TransparencyStateShard NO_TRANSPARENCY =
            new RenderStateShard.TransparencyStateShard("no_transparency", RenderSystem::disableBlend, () -> {
            });
    /** Vanilla's additive state: both factors are ONE, so vertex alpha does not scale the added colour. */
    public static final RenderStateShard.TransparencyStateShard ADDITIVE_TRANSPARENCY =
            new RenderStateShard.TransparencyStateShard(
                    "additive_transparency",
                    () -> {
                        RenderSystem.enableBlend();
                        RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
                    },
                    () -> {
                        RenderSystem.disableBlend();
                        RenderSystem.defaultBlendFunc();
                    });
    /**
     * Source alpha scales what is added. This is the transparency the node's alpha-additive type uses: the atlas keeps
     * straight alpha, so ONE as the source factor would add the bright RGB of transparent texels and blotch the node.
     */
    public static final RenderStateShard.TransparencyStateShard LIGHTNING_TRANSPARENCY =
            new RenderStateShard.TransparencyStateShard(
                    "lightning_transparency",
                    () -> {
                        RenderSystem.enableBlend();
                        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
                    },
                    () -> {
                        RenderSystem.disableBlend();
                        RenderSystem.defaultBlendFunc();
                    });
    public static final RenderStateShard.TransparencyStateShard TRANSLUCENT_TRANSPARENCY =
            new RenderStateShard.TransparencyStateShard(
                    "translucent_transparency",
                    () -> {
                        RenderSystem.enableBlend();
                        RenderSystem.defaultBlendFunc();
                    },
                    () -> {
                        RenderSystem.disableBlend();
                        RenderSystem.defaultBlendFunc();
                    });

    public static final RenderStateShard.OutputStateShard PARTICLES_TARGET = new RenderStateShard.OutputStateShard(
            "particles_target",
            () -> Minecraft.getInstance().getMainRenderTarget().bindWrite(false),
            () -> Minecraft.getInstance().getMainRenderTarget().bindWrite(false));

    private PortRenderStates() {
    }
}
