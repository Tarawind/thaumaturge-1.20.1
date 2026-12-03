package com.leclowndu93150.thaumaturge.debug.client;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.port.client.DeltaTracker;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;

@EventBusSubscriber(value = Dist.CLIENT, modid = TTIds.MODID, bus = EventBusSubscriber.Bus.MOD)
public final class TTDebugHudEvents {
    private static final ResourceLocation EXPERIENCE_BAR = new ResourceLocation("minecraft", "experience_bar");
    private static final RaycastDebugOverlay OVERLAY = new RaycastDebugOverlay();

    private TTDebugHudEvents() {}

    @SubscribeEvent
    public static void registerLayers(RegisterGuiOverlaysEvent event) {
        event.registerAbove(
                EXPERIENCE_BAR,
                TTIds.rl("raycast_debug").getPath(),
                (gui, graphics, partialTick, width, height) ->
                        OVERLAY.render(graphics, DeltaTracker.of(partialTick)));
    }
}
