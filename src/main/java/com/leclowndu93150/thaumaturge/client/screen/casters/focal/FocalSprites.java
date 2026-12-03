package com.leclowndu93150.thaumaturge.client.screen.casters.focal;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.api.spell.part.SpellPartKind;
import com.leclowndu93150.thaumaturge.client.screen.TTScreenTextures;
import com.leclowndu93150.thaumaturge.port.client.PortGui;
import net.minecraft.resources.ResourceLocation;

/**
 * The focal manipulator's own art. These were gui sprites from the 1.21 {@code minecraft:gui} atlas, which 1.20.1 does
 * not have: each one now lives as a plain texture under {@code textures/gui/focal}, and the scaling its {@code .mcmeta}
 * declared is registered here so {@link PortGui} can reproduce it (nine_slice border, or tiling).
 */
public final class FocalSprites {
    public static final ResourceLocation FRAME = nineSlice("frame", 294, 294, 19);
    public static final ResourceLocation WELL = nineSlice("well", 276, 276, 10);
    public static final ResourceLocation FIELD = nineSlice("field", 40, 40, 4);
    public static final ResourceLocation SLOT = stretch("slot", 18, 18);
    public static final ResourceLocation CELL = stretch("cell", 22, 22);
    public static final ResourceLocation SELECTION = stretch("selection", 24, 24);
    public static final ResourceLocation SCROLL_THUMB = stretch("scroll_thumb", 6, 18);
    public static final ResourceLocation SIGIL = stretch("sigil", 128, 128);
    public static final ResourceLocation DIVIDER = tiled("divider", 32, 2);
    public static final ResourceLocation BAR_FILL = tiled("bar_fill", 16, 4);
    public static final ResourceLocation BAR_FILL_OVER = tiled("bar_fill_over", 16, 4);
    public static final ResourceLocation WARN = stretch("warn", 9, 9);
    public static final ResourceLocation BUTTON_NORMAL = nineSlice("button_normal", 12, 12, 3);
    public static final ResourceLocation BUTTON_HOVER = nineSlice("button_hover", 12, 12, 3);
    public static final ResourceLocation BUTTON_PRESSED = nineSlice("button_pressed", 12, 12, 3);
    public static final ResourceLocation TAB_NORMAL = stretch("tab_normal", 26, 20);
    public static final ResourceLocation TAB_HOVER = stretch("tab_hover", 26, 20);
    public static final ResourceLocation TAB_SELECTED = stretch("tab_selected", 26, 20);
    public static final ResourceLocation GLYPH_CHECK = stretch("glyph_check", 10, 10);
    public static final ResourceLocation GLYPH_DOWN = stretch("glyph_down", 8, 8);
    public static final ResourceLocation GLYPH_LEFT = stretch("glyph_left", 8, 8);
    public static final ResourceLocation GLYPH_RIGHT = stretch("glyph_right", 8, 8);
    public static final ResourceLocation GLYPH_MINUS = stretch("glyph_minus", 8, 8);
    public static final ResourceLocation GLYPH_PLUS = stretch("glyph_plus", 8, 8);

    public static final ResourceLocation CABINET = TTScreenTextures.FOCAL_CABINET;
    public static final ResourceLocation STRIP = TTScreenTextures.FOCAL_STRIP;
    public static final ResourceLocation COMPLEXITY = TTIds.rl("textures/gui/complex.png");
    public static final ResourceLocation CRYSTAL = TTIds.rl("textures/item/essentia_crystal.png");
    /** The 1.21 enchanting-table sprite is gone; this is the mod's own orb, drawn from its 9x9 area. */
    public static final ResourceLocation XP_ORB = TTIds.rl("textures/gui/focal/xp_orb.png");

    public static final int SLOT_SIZE = 18;
    public static final int CELL_SIZE = 22;
    public static final int SELECTION_SIZE = 24;
    public static final int SCROLL_THUMB_W = 6;
    public static final int SCROLL_THUMB_H = 18;
    public static final int SIGIL_SIZE = 128;
    public static final int DIVIDER_H = 2;
    public static final int BAR_FILL_H = 4;
    public static final int WARN_SIZE = 9;
    public static final int TAB_W = 26;
    public static final int TAB_H = 20;
    public static final int TAB_ICON = 12;
    public static final int GLYPH_CHECK_SIZE = 10;
    public static final int GLYPH_SIZE = 8;

    public static final int CABINET_W = 68;
    public static final int CABINET_H = 238;
    public static final int STRIP_TEXTURE = TTScreenTextures.TEX_SIZE;
    public static final int LINK_U = 56;
    public static final int LINK_V = 234;
    public static final int LINK_SIZE = 8;
    public static final int SPLIT_LEFT_U = 8;
    public static final int SPLIT_RIGHT_U = 24;
    public static final int SPLIT_MID_U = 72;
    public static final int SPLIT_V = 242;
    public static final int SPLIT_END_W = 16;
    public static final int SPLIT_MID_W = 24;
    public static final int SPLIT_H = 14;
    public static final int COMPLEXITY_TEXTURE = 16;
    public static final int CRYSTAL_TEXTURE = 16;
    public static final int XP_ORB_TEXTURE = 16;
    public static final int XP_ORB_U = 3;
    public static final int XP_ORB_V = 3;
    public static final int XP_ORB_SIZE = 9;

    static {
        for (SpellPartKind kind : SpellPartKind.values()) {
            stretch(tabIconName(kind, false), TAB_ICON, TAB_ICON);
            stretch(tabIconName(kind, true), TAB_ICON, TAB_ICON);
        }
    }

    private FocalSprites() {}

    public static ResourceLocation tabIcon(SpellPartKind kind, boolean selected) {
        return texture(tabIconName(kind, selected));
    }

    private static String tabIconName(SpellPartKind kind, boolean selected) {
        return "icon_" + kind.getSerializedName() + (selected ? "_selected" : "");
    }

    private static ResourceLocation texture(String name) {
        return TTIds.rl("textures/gui/focal/" + name + ".png");
    }

    private static ResourceLocation stretch(String name, int width, int height) {
        ResourceLocation texture = texture(name);
        PortGui.stretch(texture, width, height);
        return texture;
    }

    private static ResourceLocation nineSlice(String name, int width, int height, int border) {
        ResourceLocation texture = texture(name);
        PortGui.nineSlice(texture, width, height, border);
        return texture;
    }

    private static ResourceLocation tiled(String name, int width, int height) {
        ResourceLocation texture = texture(name);
        PortGui.tiled(texture, width, height);
        return texture;
    }
}
