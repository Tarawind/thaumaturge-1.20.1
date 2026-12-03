package com.leclowndu93150.thaumaturge.content.workbench;

import com.leclowndu93150.thaumaturge.port.PortEvents;
import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.api.recipe.RegisterWorkbenchAuraSourcesEvent;
import com.leclowndu93150.thaumaturge.api.recipe.RegisterWorkbenchVisSourcesEvent;
import com.leclowndu93150.thaumaturge.content.aura.relay.VisRelayWorkbenchSource;
import com.leclowndu93150.thaumaturge.registry.TTWorkbenchSources;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

@EventBusSubscriber(modid = TTIds.MODID, bus = EventBusSubscriber.Bus.MOD)
public final class WorkbenchSourceRegistration {
    private WorkbenchSourceRegistration() {}

    @SubscribeEvent
    public static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            RegisterWorkbenchVisSourcesEvent visSources = new RegisterWorkbenchVisSourcesEvent();
            visSources.register(new VisRelayWorkbenchSource());
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(visSources);
            TTWorkbenchSources.registerVisSources(visSources.sources());

            RegisterWorkbenchAuraSourcesEvent auraSources = PortEvents.post(new RegisterWorkbenchAuraSourcesEvent());
            TTWorkbenchSources.registerAuraSources(auraSources.sources());
        });
    }
}
