package com.leclowndu93150.thaumaturge.port.client;

import net.minecraft.client.gui.GuiGraphics;

public interface LayeredDraw {

    interface Layer {
        void render(GuiGraphics graphics, DeltaTracker deltaTracker);
    }
}
