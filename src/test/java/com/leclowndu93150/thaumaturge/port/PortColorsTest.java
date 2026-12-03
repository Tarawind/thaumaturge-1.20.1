package com.leclowndu93150.thaumaturge.port;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class PortColorsTest {
    @Test
    void argbPixelsAreConvertedToTheAbgrLayoutNativeImageWrites() {
        // Brass gold as authored in ARGB; NativeImage.setPixelRGBA expects ABGR.
        assertEquals(0xFF1CA1EE, PortColors.fromArgb32(0xFFEEA11C));
    }

    @Test
    void channelAccessorsReadArgb() {
        int argb = PortColors.color(0x80, 0xEE, 0xA1, 0x1C);
        assertEquals(0x80, PortColors.alpha(argb));
        assertEquals(0xEE, PortColors.red(argb));
        assertEquals(0xA1, PortColors.green(argb));
        assertEquals(0x1C, PortColors.blue(argb));
    }
}
