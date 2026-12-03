package com.leclowndu93150.thaumaturge.client.taint.overlay;

import com.leclowndu93150.thaumaturge.TTIds;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = TTIds.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class TaintOverlayLayers {
    private TaintOverlayLayers() {}

    @SubscribeEvent
    public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        // Parked: 1.20.1's event exposes only the player skin map, not a list of every entity type.
        for (String skin : event.getSkins()) {
            if (event.getSkin(skin) != null) {
                addTaintedLayer(event.getSkin(skin));
            }
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void addTaintedLayer(LivingEntityRenderer<?, ?> renderer) {
        renderer.addLayer(new TaintOverlayLayer(renderer));
    }
}
