package com.leclowndu93150.thaumaturge.client.render;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.Thaumaturge;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import java.io.InputStream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.util.FastColor.ABGR32;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

/**
 * Aura-node textures. {@link #TEXTURE} is the authored straight-alpha atlas used by node layers. {@link #GLOW} is a
 * generated copy whose wisp strip is premultiplied for {@code WispRenderer}'s additive shader; without that, the
 * bright RGB stored in transparent texels is added and the wisp grows a solid halo.
 */
@EventBusSubscriber(modid = TTIds.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class NodeTexture {
    public static final ResourceLocation TEXTURE = TTIds.rl("textures/misc/auranodes.png");
    /** Single-frame white star used by the unaided/empty faint path. */
    public static final ResourceLocation FAINT = TTIds.rl("textures/misc/node_faint.png");
    /** Generated premultiplied wisp-glow copy of {@link #TEXTURE}; not a file in the resource pack. */
    public static final ResourceLocation GLOW = TTIds.rl("textures/misc/auranodes_glow.png");

    /** The atlas is a square grid of animation frames; {@link WispRenderer} samples the same grid. */
    public static final int GRID = 32;
    /** The strip whose frames are wisps, and therefore the only strip {@link #GLOW} premultiplies. */
    public static final int WISP_STRIP = 25;
    /** The listener that regenerates {@link #GLOW}; a constant so a test can see what is handed to the event. */
    static final ResourceManagerReloadListener RELOAD_LISTENER = NodeTexture::reload;

    private NodeTexture() {}

    @SubscribeEvent
    static void onRegisterReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(RELOAD_LISTENER);
    }

    private static void reload(ResourceManager resources) {
        replaceGlow(Minecraft.getInstance().getTextureManager(), resources);
    }

    /**
     * Rebuilds {@link #GLOW} from the atlas currently in the pack and installs it under the same id, so render types
     * built from that id keep working. The previous registration is released before the replacement is registered,
     * so the close happens on this path instead of being left to what the texture manager does with a displaced
     * registration. Split from the reload listener so the replacement can be driven without a client.
     */
    static void replaceGlow(TextureManager textures, ResourceManager resources) {
        DynamicTexture glow;
        try (InputStream stream = resources.open(TEXTURE)) {
            NativeImage pixels = readGlowPixels(stream);
            try {
                glow = new DynamicTexture(pixels);
            } catch (RuntimeException | Error e) {
                pixels.close();
                throw e;
            }
        } catch (IOException e) {
            // Keep the texture that is already registered: a broken pack must not take wisps down with it.
            Thaumaturge.LOGGER.error("Could not prepare wisp glow texture {}", TEXTURE, e);
            return;
        }
        textures.release(GLOW);
        textures.register(GLOW, glow);
    }

    /** Reads the atlas with only the wisp strip premultiplied; the caller owns the returned pixels. */
    private static NativeImage readGlowPixels(InputStream stream) throws IOException {
        NativeImage image = NativeImage.read(stream);
        try {
            premultiplyWispStrip(image);
            return image;
        } catch (RuntimeException | Error e) {
            image.close();
            throw e;
        }
    }

    private static void premultiplyWispStrip(NativeImage image) {
        int stripHeight = image.getHeight() / GRID;
        int firstRow = WISP_STRIP * stripHeight;
        for (int y = firstRow; y < firstRow + stripHeight; y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int color = image.getPixelRGBA(x, y);
                int alpha = ABGR32.alpha(color);
                image.setPixelRGBA(
                        x,
                        y,
                        ABGR32.color(
                                alpha,
                                ABGR32.blue(color) * alpha / 255,
                                ABGR32.green(color) * alpha / 255,
                                ABGR32.red(color) * alpha / 255));
            }
        }
    }
}
