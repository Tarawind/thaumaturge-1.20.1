package com.leclowndu93150.thaumaturge.client.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.FastColor.ABGR32;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;

/** Regression guard: the generated wisp-glow atlas premultiplies exactly one strip and survives F3+T. */
class NodeTextureGlowReloadTest {
    private static final int STRIP_HEIGHT = 4;
    private static final int WIDTH = 3;
    private static final int WISP_SOFT_ROW = NodeTexture.WISP_STRIP * STRIP_HEIGHT + 1;

    @Test
    void aReloadInstallsTheAtlasWithOnlyTheWispStripPremultiplied() throws IOException {
        byte[] atlas = syntheticAtlas();
        ResourceManager resources = mock(ResourceManager.class);
        TextureManager textures = mock(TextureManager.class);
        when(resources.open(NodeTexture.TEXTURE)).thenAnswer(call -> new ByteArrayInputStream(atlas));

        NodeTexture.replaceGlow(textures, resources);

        InOrder order = inOrder(textures);
        order.verify(textures).release(NodeTexture.GLOW);
        ArgumentCaptor<AbstractTexture> installed = ArgumentCaptor.forClass(AbstractTexture.class);
        order.verify(textures).register(eq(NodeTexture.GLOW), installed.capture());

        DynamicTexture glow = assertInstanceOf(DynamicTexture.class, installed.getValue());
        try (NativeImage source = NativeImage.read(new ByteArrayInputStream(atlas))) {
            // The pack keeps a transparent texel's colour, so zeroing it below is the premultiply and not the decoder.
            assertEquals(ABGR32.color(0, 230, 180, 90), source.getPixelRGBA(1, WISP_SOFT_ROW));
            assertEquals(ABGR32.color(128, 200, 100, 50), source.getPixelRGBA(0, WISP_SOFT_ROW));
        }
        assertAtlas(glow.getPixels(), atlas);
        // Hand-computed cases for the three alpha classes: soft, transparent-with-glow, opaque.
        assertEquals(ABGR32.color(128, 100, 50, 25), glow.getPixels().getPixelRGBA(0, WISP_SOFT_ROW));
        assertEquals(0, glow.getPixels().getPixelRGBA(1, WISP_SOFT_ROW));
        assertEquals(ABGR32.color(255, 10, 20, 30), glow.getPixels().getPixelRGBA(2, WISP_SOFT_ROW));
        // The glow is generated from TEXTURE; it is never read from the pack under its own id.
        verify(resources, never()).open(NodeTexture.GLOW);
    }

    @Test
    void everyReloadInstallsAFreshPremultipliedTexture() throws IOException {
        byte[] atlas = syntheticAtlas();
        ResourceManager resources = mock(ResourceManager.class);
        TextureManager textures = mock(TextureManager.class);
        when(resources.open(NodeTexture.TEXTURE)).thenAnswer(call -> new ByteArrayInputStream(atlas));

        NodeTexture.replaceGlow(textures, resources);
        NodeTexture.replaceGlow(textures, resources);

        // The manager is a mock, so the released textures stay readable for this check.
        ArgumentCaptor<AbstractTexture> installed = ArgumentCaptor.forClass(AbstractTexture.class);
        verify(textures, times(2)).register(eq(NodeTexture.GLOW), installed.capture());
        List<AbstractTexture> reloads = installed.getAllValues();
        assertNotSame(reloads.get(0), reloads.get(1), "a reload must install fresh pixels, never reuse the previous one");
        assertAtlas(assertInstanceOf(DynamicTexture.class, reloads.get(1)).getPixels(), atlas);
        InOrder order = inOrder(textures);
        order.verify(textures).release(NodeTexture.GLOW);
        order.verify(textures).register(eq(NodeTexture.GLOW), any(AbstractTexture.class));
        order.verify(textures).release(NodeTexture.GLOW);
        order.verify(textures).register(eq(NodeTexture.GLOW), any(AbstractTexture.class));
    }

    @Test
    void aFailedReadMakesNoTextureManagerCalls() throws IOException {
        TextureManager textures = mock(TextureManager.class);
        ResourceManager resources = mock(ResourceManager.class);
        when(resources.open(NodeTexture.TEXTURE)).thenThrow(new IOException("pack is broken"));

        NodeTexture.replaceGlow(textures, resources);

        // Releasing before the read would take wisps down with a broken pack.
        verifyNoInteractions(textures);
    }

    @Test
    void resourceReloadsAreWiredToTheGlowRebuild() throws NoSuchMethodException {
        Method listener = NodeTexture.class.getDeclaredMethod(
                "onRegisterReloadListeners", RegisterClientReloadListenersEvent.class);
        assertNotNull(listener.getAnnotation(SubscribeEvent.class), "Forge only calls an annotated reload listener");
        RegisterClientReloadListenersEvent event = mock(RegisterClientReloadListenersEvent.class);

        NodeTexture.onRegisterReloadListeners(event);

        ArgumentCaptor<PreparableReloadListener> registered =
                ArgumentCaptor.forClass(PreparableReloadListener.class);
        verify(event).registerReloadListener(registered.capture());
        assertSame(NodeTexture.RELOAD_LISTENER, registered.getValue());
    }

    @Test
    void theAuthoredAtlasKeepsItsGlowFramesInThePremultipliedStrip() throws IOException {
        Path path = Path.of(
                System.getProperty("thaumaturge.testResourceRoot", "src/main/resources"),
                "assets/thaumaturge/textures/misc/auranodes.png");
        try (InputStream stream = Files.newInputStream(path); NativeImage image = NativeImage.read(stream)) {
            assertEquals(0, image.getHeight() % NodeTexture.GRID, "the atlas must divide into whole strips");
            int stripHeight = image.getHeight() / NodeTexture.GRID;
            int stripPixels = image.getWidth() * stripHeight;
            int soft = 0;
            int transparentGlow = 0;
            for (int y = NodeTexture.WISP_STRIP * stripHeight;
                    y < (NodeTexture.WISP_STRIP + 1) * stripHeight;
                    y++) {
                for (int x = 0; x < image.getWidth(); x++) {
                    int color = image.getPixelRGBA(x, y);
                    int alpha = ABGR32.alpha(color);
                    if (alpha == 0 && color != 0) {
                        transparentGlow++;
                    } else if (alpha > 0 && alpha < 255) {
                        soft++;
                    }
                }
            }
            // The glow frames are the atlas's large soft-alpha block; if this fails the frames moved and
            // NodeTexture.WISP_STRIP has to follow them.
            assertTrue(soft > stripPixels / 5, "wisp strip has " + soft + " soft texels of " + stripPixels);
            assertTrue(
                    transparentGlow > stripPixels / 50,
                    "wisp strip has " + transparentGlow + " transparent glow texels of " + stripPixels);
        }
    }

    private static void assertAtlas(NativeImage glow, byte[] atlas) throws IOException {
        try (NativeImage source = NativeImage.read(new ByteArrayInputStream(atlas))) {
            assertEquals(source.getWidth(), glow.getWidth());
            assertEquals(source.getHeight(), glow.getHeight());
            for (int y = 0; y < source.getHeight(); y++) {
                boolean wisp = y / STRIP_HEIGHT == NodeTexture.WISP_STRIP;
                for (int x = 0; x < source.getWidth(); x++) {
                    int original = source.getPixelRGBA(x, y);
                    assertEquals(
                            wisp ? premultiplied(original) : original,
                            glow.getPixelRGBA(x, y),
                            "pixel " + x + "," + y + " of strip " + y / STRIP_HEIGHT);
                }
            }
        }
    }

    private static int premultiplied(int color) {
        int alpha = ABGR32.alpha(color);
        return ABGR32.color(
                alpha,
                ABGR32.blue(color) * alpha / 255,
                ABGR32.green(color) * alpha / 255,
                ABGR32.red(color) * alpha / 255);
    }

    private static byte[] syntheticAtlas() throws IOException {
        try (NativeImage image = new NativeImage(WIDTH, NodeTexture.GRID * STRIP_HEIGHT, true)) {
            for (int y = 0; y < image.getHeight(); y++) {
                for (int x = 0; x < WIDTH; x++) {
                    int alpha = switch ((x + y) % 3) {
                        case 0 -> 255;
                        case 1 -> 128;
                        default -> 0;
                    };
                    image.setPixelRGBA(x, y, ABGR32.color(alpha, 40 + x * 20, 90 + y % 7, 200 - x * 30));
                }
            }
            image.setPixelRGBA(0, WISP_SOFT_ROW, ABGR32.color(128, 200, 100, 50));
            image.setPixelRGBA(1, WISP_SOFT_ROW, ABGR32.color(0, 230, 180, 90));
            image.setPixelRGBA(2, WISP_SOFT_ROW, ABGR32.color(255, 10, 20, 30));
            return image.asByteArray();
        }
    }
}
