package com.leclowndu93150.thaumaturge.client.hud;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.client.casters.RadialFocusOverlay;
import com.leclowndu93150.thaumaturge.client.render.GuiBlend;
import com.leclowndu93150.thaumaturge.port.client.DeltaTracker;
import com.leclowndu93150.thaumaturge.port.client.LayeredDraw;
import java.util.List;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import net.minecraft.resources.ResourceLocation;

@EventBusSubscriber(value = Dist.CLIENT, modid = TTIds.MODID, bus = EventBusSubscriber.Bus.MOD)
public final class TTHudEvents {
    /** The vanilla experience bar layer; Forge 1.20.1 identifies overlays by resource location. */
    private static final ResourceLocation EXPERIENCE_BAR = new ResourceLocation("minecraft", "experience_bar");

    private TTHudEvents() {}

    @SubscribeEvent
    public static void registerLayers(RegisterGuiOverlaysEvent event) {
        registerAboveExperience(event, "hover_hud", new HoverHudOverlay());
        registerAboveExperience(
                event,
                "left_hud_stack",
                new LeftHudStack(
                        List.of(CasterHudOverlay.dialGauge(), new AuraHudOverlay(), new SanityHudOverlay())));
        registerAboveExperience(event, "knowledge_gain", new KnowledgeGainOverlay());
        registerAboveExperience(event, "caster_hud", new CasterHudOverlay());
        registerAboveExperience(event, "recharge_hud", new RechargeHudOverlay());
        registerAboveExperience(event, "radial_focus", new RadialFocusOverlay());
    }

    private static void registerAboveExperience(
            RegisterGuiOverlaysEvent event, String id, LayeredDraw.Layer layer) {
        event.registerAbove(EXPERIENCE_BAR, id, overlay(layer));
    }

    private static IGuiOverlay overlay(LayeredDraw.Layer layer) {
        LayeredDraw.Layer blended = GuiBlend.alphaBlendedLayer(layer);
        return (gui, graphics, partialTick, width, height) ->
                blended.render(graphics, DeltaTracker.of(partialTick));
    }
}
