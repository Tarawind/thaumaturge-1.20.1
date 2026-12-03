package com.leclowndu93150.thaumaturge.client.render;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;

/**
 * Normalised 0..1 sprite coordinates.
 *
 * <p>1.20.1's {@link TextureAtlasSprite#getU(double)} and {@link TextureAtlasSprite#getV(double)} are the asset-space
 * helpers: they take 0..16 texture coordinates and divide by 16. Handing them a 0..1 value silently samples a 1/16
 * corner of the sprite, which is exactly the fault that flattened the infusion pillars. Everything that authors its
 * UVs in 0..1 goes through this class instead.
 */
public final class SpriteUv {
    private SpriteUv() {}

    public static float u(TextureAtlasSprite sprite, float u) {
        return map(u, sprite.getU0(), sprite.getU1());
    }

    public static float v(TextureAtlasSprite sprite, float v) {
        return map(v, sprite.getV0(), sprite.getV1());
    }

    /** Maps a normalised value onto a sprite's atlas bounds; kept separate so it can be unit tested. */
    public static float map(float value, float min, float max) {
        return min + (max - min) * value;
    }
}
