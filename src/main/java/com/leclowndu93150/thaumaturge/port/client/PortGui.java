package com.leclowndu93150.thaumaturge.port.client;

import com.mojang.logging.LogUtils;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

/**
 * {@code GuiGraphics#blitSprite} only exists from 1.21, and there it resolves a name inside the {@code minecraft:gui}
 * atlas, which 1.20.1 does not have. Stitching those names into the block atlas instead only ever found the missing
 * texture checker, so this keeps the call shape for plain textures under {@code textures/gui/} and reproduces the
 * scaling their {@code .mcmeta} asked for: {@code nine_slice} keeps its border at its native size, {@code tile} repeats,
 * and everything else stretches to the requested size.
 */
public final class PortGui {
    private static final Logger LOGGER = LogUtils.getLogger();

    private record Sprite(int width, int height, int border, boolean tile) {}

    private static final Map<ResourceLocation, Sprite> SPRITES = new HashMap<>();

    private PortGui() {}

    /** A texture drawn stretched across the whole requested area. */
    public static void stretch(ResourceLocation texture, int width, int height) {
        SPRITES.put(texture, new Sprite(width, height, 0, false));
    }

    /** A texture whose border keeps its pixel size while the middle stretches (1.21's {@code nine_slice}). */
    public static void nineSlice(ResourceLocation texture, int width, int height, int border) {
        SPRITES.put(texture, new Sprite(width, height, border, false));
    }

    /** A texture repeated at its native size until the area is covered (1.21's {@code tile}). */
    public static void tiled(ResourceLocation texture, int width, int height) {
        SPRITES.put(texture, new Sprite(width, height, 0, true));
    }

    public static void blitSprite(
            GuiGraphics graphics, ResourceLocation texture, int x, int y, int width, int height) {
        Sprite sprite = SPRITES.get(texture);
        if (sprite == null) {
            LOGGER.error("gui texture {} was drawn without registering its size with PortGui", texture);
            graphics.blit(texture, x, y, width, height, 0.0F, 0.0F, width, height, width, height);
            return;
        }
        if (width <= 0 || height <= 0) {
            return;
        }
        if (sprite.tile()) {
            blitTiled(graphics, texture, x, y, width, height, sprite);
        } else if (sprite.border() > 0) {
            blitNineSlice(graphics, texture, x, y, width, height, sprite);
        } else {
            graphics.blit(texture, x, y, width, height, 0.0F, 0.0F, sprite.width(), sprite.height(),
                    sprite.width(), sprite.height());
        }
    }

    private static void blitNineSlice(
            GuiGraphics graphics, ResourceLocation texture, int x, int y, int width, int height, Sprite sprite) {
        int texWidth = sprite.width();
        int texHeight = sprite.height();
        // The border may not eat the whole sprite when it is drawn smaller than twice the border.
        int border = Math.min(sprite.border(), Math.min(width, height) / 2);
        if (border <= 0) {
            graphics.blit(texture, x, y, width, height, 0.0F, 0.0F, texWidth, texHeight, texWidth, texHeight);
            return;
        }
        int middleWidth = width - 2 * border;
        int middleHeight = height - 2 * border;
        int texMiddleWidth = texWidth - 2 * border;
        int texMiddleHeight = texHeight - 2 * border;
        int right = x + width - border;
        int bottom = y + height - border;

        piece(graphics, texture, x, y, border, border, 0, 0, border, border, sprite);
        piece(graphics, texture, right, y, border, border, texWidth - border, 0, border, border, sprite);
        piece(graphics, texture, x, bottom, border, border, 0, texHeight - border, border, border, sprite);
        piece(graphics, texture, right, bottom, border, border, texWidth - border, texHeight - border, border, border,
                sprite);

        piece(graphics, texture, x + border, y, middleWidth, border, border, 0, texMiddleWidth, border, sprite);
        piece(graphics, texture, x + border, bottom, middleWidth, border, border, texHeight - border, texMiddleWidth,
                border, sprite);
        piece(graphics, texture, x, y + border, border, middleHeight, 0, border, border, texMiddleHeight, sprite);
        piece(graphics, texture, right, y + border, border, middleHeight, texWidth - border, border, border,
                texMiddleHeight, sprite);

        piece(graphics, texture, x + border, y + border, middleWidth, middleHeight, border, border, texMiddleWidth,
                texMiddleHeight, sprite);
    }

    private static void blitTiled(
            GuiGraphics graphics, ResourceLocation texture, int x, int y, int width, int height, Sprite sprite) {
        for (int offsetY = 0; offsetY < height; offsetY += sprite.height()) {
            int pieceHeight = Math.min(sprite.height(), height - offsetY);
            for (int offsetX = 0; offsetX < width; offsetX += sprite.width()) {
                int pieceWidth = Math.min(sprite.width(), width - offsetX);
                piece(graphics, texture, x + offsetX, y + offsetY, pieceWidth, pieceHeight, 0, 0, pieceWidth,
                        pieceHeight, sprite);
            }
        }
    }

    private static void piece(
            GuiGraphics graphics,
            ResourceLocation texture,
            int x,
            int y,
            int width,
            int height,
            int u,
            int v,
            int uWidth,
            int vHeight,
            Sprite sprite) {
        if (width <= 0 || height <= 0) {
            return;
        }
        graphics.blit(texture, x, y, width, height, u, v, uWidth, vHeight, sprite.width(), sprite.height());
    }
}
