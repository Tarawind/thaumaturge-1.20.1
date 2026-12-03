package com.leclowndu93150.thaumaturge.compat.jei;

import com.leclowndu93150.thaumaturge.api.aspect.AspectInstance;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/** Draws the aspect cost of a recipe as a row of icons with amounts, the way the book shows it. */
public final class AspectStrip {
    public static final int ICON = 16;
    private static final int GAP = 2;

    private AspectStrip() {}

    /** Returns the width consumed, so a category can centre the strip. */
    public static int draw(GuiGraphics gui, List<AspectInstance> aspects, int x, int y) {
        int cursor = x;
        for (AspectInstance instance : aspects) {
            IAspect aspect = instance.aspect().value();
            gui.blit(aspect.texture(), cursor, y, 0, 0, ICON, ICON, ICON, ICON);
            String amount = Integer.toString(instance.amount());
            gui.drawString(Minecraft.getInstance().font, amount, cursor + ICON - 1, y + ICON - 8, 0xFFFFFF, true);
            cursor += ICON + GAP;
        }
        return cursor - x;
    }

    /** Name of the aspect, used in tooltips and for stable ordering. */
    public static String name(AspectInstance instance) {
        return instance.aspect()
                .unwrapKey()
                .map(key -> key.location().getPath())
                .orElse("unknown");
    }
}
