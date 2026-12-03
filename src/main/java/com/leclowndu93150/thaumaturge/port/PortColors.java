package com.leclowndu93150.thaumaturge.port;
import com.leclowndu93150.thaumaturge.port.PortColors;

import net.minecraft.util.FastColor.ARGB32;

public final class PortColors {

    private PortColors() {
    }

    /** 1.21 signature: alpha + packed RGB. */
    public static int color(int alpha, int rgb) {
        return (alpha << 24) | (rgb & 0xFFFFFF);
    }

    public static int color(int alpha, int red, int green, int blue) {
        return ARGB32.color(alpha, red, green, blue);
    }

    public static int alpha(int argb) {
        return (argb >>> 24) & 0xFF;
    }

    public static int red(int argb) {
        return (argb >> 16) & 0xFF;
    }

    public static int green(int argb) {
        return (argb >> 8) & 0xFF;
    }

    public static int blue(int argb) {
        return argb & 0xFF;
    }

    public static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    public static int opaque(int rgb) {
        return 0xFF000000 | (rgb & 0xFFFFFF);
    }

    /** NativeImage packs pixels as ABGR; callers work in ARGB. */
    public static int fromArgb32(int argb) {
        int alpha = (argb >>> 24) & 0xFF;
        int red = (argb >> 16) & 0xFF;
        int green = (argb >> 8) & 0xFF;
        int blue = argb & 0xFF;
        return (alpha << 24) | (blue << 16) | (green << 8) | red;
    }

    public static int colorFromFloat(int ignored, float red, float green, float blue) {
        return colorFromFloat(1.0F, red, green, blue);
    }

    public static int colorFromFloat(float alpha, float red, float green, float blue) {
        return color(
                (int) (alpha * 255.0F), (int) (red * 255.0F), (int) (green * 255.0F), (int) (blue * 255.0F));
    }
}
